package com.cosmocats.cosmo_cats.exception;

import java.util.UUID;

public class ProductAlreadyExistsException extends RuntimeException {
    public ProductAlreadyExistsException(String name) {
        super("Product with name '" + name + "' already exists");
    }

    public ProductAlreadyExistsException(UUID id) {
        super("Product with id " + id + " already exists");
    }
}
