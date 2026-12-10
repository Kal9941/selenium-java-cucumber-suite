package io.github.kal9941.saucedemo.api;

import com.networknt.schema.Error;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Runtime contract validation against the JSON Schemas in {@code src/test/resources/schemas/}.
 * Every schema sets {@code additionalProperties: false}: an unexpected field is a contract
 * violation, not noise ({@code .agents/AGENTS.md} {@code [R-SCHEMA]}).
 */
public final class Contracts {

    private static final SchemaRegistry REGISTRY = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_7);
    private static final Map<String, Schema> CACHE = new ConcurrentHashMap<>();

    private Contracts() {
    }

    /**
     * Validates {@code json} against {@code schemas/<schemaName>.json}.
     *
     * @param operation label used in the error, e.g. {@code "GET /users"}
     * @throws ContractViolationError listing every violation, never only the first
     */
    public static void assertContract(String schemaName, String json, String operation) {
        Schema schema = CACHE.computeIfAbsent(schemaName,
                name -> REGISTRY.getSchema(SchemaLocation.of("classpath:schemas/" + name + ".json")));
        List<Error> errors = schema.validate(json, InputFormat.JSON);
        if (!errors.isEmpty()) {
            String details = errors.stream().map(error -> "  - " + error).collect(Collectors.joining("\n"));
            throw new ContractViolationError(
                    "Contract violation [" + operation + "] against '" + schemaName + "': " + errors.size() + " issue(s)\n" + details);
        }
    }

    /** Thrown when a payload breaks its contract; the classifier maps it to API_CONTRACT. */
    public static final class ContractViolationError extends AssertionError {
        private static final long serialVersionUID = 1L;

        public ContractViolationError(String message) {
            super(message);
        }
    }
}
