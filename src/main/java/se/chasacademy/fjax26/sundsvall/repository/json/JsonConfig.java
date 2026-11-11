package se.chasacademy.fjax26.sundsvall.repository.json;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

///
/// We make a global Config file and initialize the mapper only once. Initializing the mapper is a heavy job.
/// If we have to put it in every repo we waste resources
public class JsonConfig {

    private static final ObjectMapper MAPPER = createMapper();

    private JsonConfig() {}

    private static ObjectMapper createMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.enable(SerializationFeature.INDENT_OUTPUT); // Makes file readable by humans
        return mapper;
    }

    public static ObjectMapper getMapper() {
        return MAPPER;
    }

}
