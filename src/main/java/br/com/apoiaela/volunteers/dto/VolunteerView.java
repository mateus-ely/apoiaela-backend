package br.com.apoiaela.volunteers.dto;

import br.com.apoiaela.supportrequests.SupportArea;
import br.com.apoiaela.volunteers.VolunteerStatus;

public record VolunteerView(Long accountId, String name, SupportArea area,
                            String registration, VolunteerStatus status) {}
