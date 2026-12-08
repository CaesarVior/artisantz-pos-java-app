package model;

import java.sql.Timestamp;

public record Meja(long idMeja, String kodeMeja, String status, Timestamp updatedAt) {
}
