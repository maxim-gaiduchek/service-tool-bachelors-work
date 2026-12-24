package ust.servicetool.common.services.sqs.service;

public interface S3EventHandler {

    void handle(String eventJson);
}
