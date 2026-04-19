import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import java.time.LocalDateTime

abstract class ModuleGuardTask : DefaultTask() {

    @get:Input
    abstract val moduleName: Property<String>

    @get:Input
    abstract val rules: MapProperty<String, List<String>>

    @get:Input
    abstract val declaredDependencies: SetProperty<String>

    @get:OutputFile
    abstract val buildReport: RegularFileProperty

    @TaskAction
    fun checkDependencies() {
        val currentModule = moduleName.get()
        val forbiddenDependencies = rules.get()[currentModule] ?: emptyList()

        val violations = mutableListOf<String>()

        project.configurations.forEach { configuration ->
            configuration.dependencies
                .filterIsInstance<ProjectDependency>()
                .forEach { dependency ->
                    val dependencyName = dependency.dependencyProject.name
                    if (dependencyName in forbiddenDependencies) {
                        violations.add(
                            "[$currentModule] -> [$dependencyName] via configuration '${configuration.name}'"
                        )
                    }
                }
        }

        val buildReportString = buildString {
            appendLine("Dependency check for module: $moduleName")
            appendLine("Check at ${LocalDateTime.now()}")
            appendLine()
            if (violations.isEmpty()) {
                appendLine("\u2705 No violations found")
            } else {
                append("\u274c VIOLATIONS FOUND")
                violations.forEach { violation ->
                    appendLine(violation)
                }
            }
        }

        buildReport.get().asFile.also {
            it.parentFile.mkdirs()
            it.writeText(buildReportString)
        }

        if (violations.isNotEmpty()) {
            throw GradleException(
                "\nDependency rule violation in module: '$currentModule'\n" +
                        violations.joinToString("\n") +
                        "\n\n See full report at: ${buildReport.get().asFile.path}"
            )
        }
    }
}