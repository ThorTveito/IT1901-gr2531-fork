package server.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class CreatePoolRequest {
    @NotBlank
    private String name;

    @NotEmpty
    private List<String> participants;

    public String getName() { return name; }
    public List<String> getParticipants() { return participants; }

    public void setName(String name) { this.name = name; }
    public void setParticipants(List<String> participants) { this.participants = participants; }
}
