package com.dvc.httpserver.config;

public record Configuration(int port, int requestLimit, String webroot) {
}
