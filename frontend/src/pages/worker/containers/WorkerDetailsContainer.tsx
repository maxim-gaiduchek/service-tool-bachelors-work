import React from 'react';

import { Col, Row } from 'antd';
import {
    UserAvatarContainer,
    UserContactsInfoCard,
} from 'features/domain/user';
import { WorkerDto, WorkerWorkInfoCard } from 'features/domain/worker';

interface WorkerDetailsContainerProps {
    worker: WorkerDto;
}

export const WorkerDetailsContainer: React.FC<WorkerDetailsContainerProps> = ({
    worker,
}) => (
    <Row gutter={8}>
        <Col flex="20%">
            <UserAvatarContainer avatars={worker.avatars} />
        </Col>
        <Col flex="39%">
            <UserContactsInfoCard user={worker} />
        </Col>
        <Col flex="39%">
            <WorkerWorkInfoCard worker={worker} />
        </Col>
    </Row>
);
