package ru.kuzmich.springdataprojection.exception;

public class ResourceDuplicateException extends RuntimeException {

    public ResourceDuplicateException(String message) {
        super(message);
    }
}
