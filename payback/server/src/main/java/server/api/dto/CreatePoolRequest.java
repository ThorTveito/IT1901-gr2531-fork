/**
 * Data Transfer Object (DTO) for creating a new Pool.
 *
 * <p>Contains the pool name and a list of participant names. Used as the request
 * body for pool creation endpoints.
 */

package server.api.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

/**
 * DTO for pool creation requests.
 */
public class CreatePoolRequest {

    @NotBlank
    private String name;

    @NotEmpty
    private List<String> participants;

    /**
     * Gets the name of the pool to be created.
     *
     * @return the pool name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the list of participant names for the pool.
     *
     * @return the list of participant names
     */
    public List<String> getParticipants() {
        return participants;
    }

    /**
     * Sets the name of the pool to be created.
     *
     * @param name the pool name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the list of participant names for the pool.
     *
     * @param participants the list of participant names
     */
    public void setParticipants(List<String> participants) {
        this.participants = participants;
    }
}
