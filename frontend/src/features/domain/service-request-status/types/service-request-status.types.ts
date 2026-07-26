export const SERVICE_REQUEST_STATUS_GROUPS = [
    'PENDING',
    'IN_PROGRESS',
    'POSTPONED',
    'SUCCESSFUL',
    'CANCELED',
] as const;

export type ServiceRequestStatusGroup =
    (typeof SERVICE_REQUEST_STATUS_GROUPS)[number];

export type ServiceRequestStatusGroupWithUndefined =
    | ServiceRequestStatusGroup
    | 'UNDEFINED';

export const CLOSED_SERVICE_REQUEST_STATUS_GROUPS: ServiceRequestStatusGroup[] =
    ['SUCCESSFUL', 'CANCELED'] as const;
