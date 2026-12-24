package ust.servicetool.service.root.service;

import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.user.Worker;

import java.util.List;

public interface NotificationService {

    void sendNewServiceRequest(ServiceRequest serviceRequest, List<Worker> recipients);
}
