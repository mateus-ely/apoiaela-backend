package br.com.apoiaela.supportrequests.dto;

import br.com.apoiaela.supportrequests.SupportArea;

import java.time.LocalDateTime;

public record QueueEntry(Long id, SupportArea area, String city, LocalDateTime createdAt) {}
