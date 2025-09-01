package net.codinux.accesslog.config

import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.inject.Singleton

@Singleton
// registers classes for reflection without registerFullHierarchy = true to get rid of warning:
// "Unable to properly register the hierarchy of the following classes for reflection"
@RegisterForReflection(classNames = [
    // LokiClient:
    "kotlinx.serialization.json.JsonArray", "kotlinx.serialization.json.JsonArray.Companion",
    "kotlinx.serialization.json.JsonObject", "kotlinx.serialization.json.JsonObject.Companion",
    "kotlinx.serialization.json.JsonPrimitive", "kotlinx.serialization.json.JsonPrimitive.Companion",
    "kotlinx.serialization.json.JsonElement", "kotlinx.serialization.json.JsonElement.Companion",
])
class NonHierarchicalConfig