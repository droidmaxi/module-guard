import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency

class ModuleGuardPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        val moduleRuleExtension = target.extensions.create(
            "moduleGuard",
            ModuleGuardExtension::class.java
        )

        val guardTask = target.tasks.register(
            "checkModuleGuard",
            ModuleGuardTask::class.java
        ) {
            moduleName.set(target.name)

            rules.set(project.provider {
                moduleRuleExtension.rules
            })

            declaredDependencies.set(
                project.provider {
                    project.configurations
                        .matching {
                            it.name in listOf(
                                "implementation", "api", "compileOnly",
                                "runtimeOnly", "compileOnlyApi"
                            )
                        }
                        .flatMap { config ->
                            config.dependencies
                                .filterIsInstance<ProjectDependency>()
                                .map {
                                    it.dependencyProject.name
                                }
                        }
                        .toSet()
                }
            )

            buildReport.set(
                project.layout.buildDirectory.file(
                    "reports/module-guard/report.txt"
                )
            )
        }

        target.tasks.matching {
            it.name == "check"
        }.configureEach {
            dependsOn(guardTask)
        }
    }
}