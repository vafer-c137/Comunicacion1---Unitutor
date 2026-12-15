package org.example.models;

public record Subject(int id, String name, String career) {
    @Override
    public String toString() {
        return name;
    }
}
