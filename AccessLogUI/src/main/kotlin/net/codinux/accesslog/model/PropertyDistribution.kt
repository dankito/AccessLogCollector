package net.codinux.accesslog.model

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
class PropertyDistribution(
    // the order is important here and has to match the order in query, otherwise Hibernate will fail to detect the constructor
    val value: String?,
    val count: Long,
) {
    override fun toString() = "$count $value"
}