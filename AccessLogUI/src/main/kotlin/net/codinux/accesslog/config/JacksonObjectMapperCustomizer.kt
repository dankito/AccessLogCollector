package net.codinux.accesslog.config

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import io.quarkus.jackson.ObjectMapperCustomizer
import jakarta.inject.Singleton
import net.dankito.datetime.serialization.KmpDateTimeModule

@Singleton
class JacksonObjectMapperCustomizer : ObjectMapperCustomizer {

    override fun customize(objectMapper: ObjectMapper) {
        objectMapper.findAndRegisterModules()
//        objectMapper.registerModule(KotlinModule.Builder().build())
        objectMapper.registerModule(KmpDateTimeModule()) // findAndRegisterModules() works for KmpDateTimeModule only in JVM but not in native mode, so add explicitly

        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)

        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL)
    }

}