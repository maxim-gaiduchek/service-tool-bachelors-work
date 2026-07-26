package ust.servicetool.service.root.service;

public interface ChatsService {

    void sendServiceRequestClosed(Long serviceRequestId, boolean closed);
}
