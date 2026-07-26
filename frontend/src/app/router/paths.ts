import { UUID } from 'node:crypto';

export const PATHS = {
    HEALTH: '/health',

    AUTH: {
        LOGIN: '/login',
        LOGOUT: '/logout',
    },

    ROOT: '/',

    USERS: {
        ROOT: '/users',
        DETAIL: (userId: number | string) => `/users/${userId}`,
        SETTINGS: (userId: number | string) => `/users/${userId}/settings`,
    },

    COMMUNICATIONS: {
        ROOT: '/communications',
        CHATS: {
            ROOT: '/communications/chats',
            DETAIL: (chatId: UUID) => `/communications/chats/${chatId}`,
        },
    },

    SERVICE: {
        ROOT: '/service',
        REQUESTS: {
            ROOT: '/service/requests',
            DETAIL: (requestId: number | string) =>
                `/service/requests/${requestId}`,
        },
        WORKERS: {
            ROOT: '/service/workers',
            DETAIL: (userId: number | string) => `/service/workers/${userId}`,
        },
    },

    FORKLIFTS: {
        ROOT: '/forklifts',
        DETAIL: (forkliftId: number | string) => `/forklifts/${forkliftId}`,
        ATTACHMENTS: {
            ROOT: '/forklifts/attachments',
            DETAIL: (forkliftComponentId: number | string) =>
                `/forklifts/attachments/${forkliftComponentId}`,
        },
    },

    COMPANIES: {
        ROOT: '/companies',
        DETAIL: (companyId: number | string) => `/companies/${companyId}`,
        CONTACT_PEOPLE: {
            ROOT: '/companies/contact-people',
            DETAIL: (userId: number | string) =>
                `/companies/contact-people/${userId}`,
        },
        CONTRACTS: {
            ROOT: '/companies/contracts',
            DETAIL: (contractId: number | string) =>
                `/companies/contracts/${contractId}`,
        },
    },

    REGIONS: {
        ROOT: '/regions',
        DETAIL: (regionId: number | string) => `/regions/${regionId}`,
    },

    LOCATIONS: {
        ROOT: '/locations',
        DETAIL: (locationId: number | string) => `/locations/${locationId}`,
    },

    SETTINGS: {
        ROOT: '/settings',
        UNITS: '/settings/units',
        REQUESTS: '/settings/requests',
    },
} as const;
