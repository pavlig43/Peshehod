package ru.pavlig43.peshehod.architecture

import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider

class ArchitectureRuleSetProvider : RuleSetProvider {
    override val ruleSetId = RuleSetId("architecture")

    override fun instance() = RuleSet(
        ruleSetId,
        listOf(
            ::ComponentAssistedInject,
            ::ComponentContextAssisted,
            ::ForbiddenComponentConstructor,
            ::ForbiddenAssistedDependency,
            ::ForbiddenManualFactory,
            ::AppGraphComponents,
        ),
    )
}
