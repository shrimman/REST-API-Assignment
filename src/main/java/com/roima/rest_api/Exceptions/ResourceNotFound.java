package com.roima.rest_api.Exceptions;

public class ResourceNotFound extends RuntimeException{
  public ResourceNotFound(String message) {
    super(message);
  }
} 