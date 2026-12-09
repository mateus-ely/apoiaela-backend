package br.com.apoiaela.supportrequests.dto;

import br.com.apoiaela.supportrequests.SupportArea;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SupportRequestView(Long id, SupportArea area, String city, LocalDateTime createdAt,
                                 Status status, String volunteerName) {
    public enum Status { WAITING, ACCEPTED }
}
