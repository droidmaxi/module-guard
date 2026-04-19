abstract class ModuleGuardExtension {

    internal val rules: MutableMap<String, List<String>> = mutableMapOf()

    fun module(name: String, cannotDependOn: List<String>) {
        rules[name] = cannotDependOn
    }
}