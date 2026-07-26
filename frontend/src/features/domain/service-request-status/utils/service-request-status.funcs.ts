import {
    SERVICE_REQUEST_STATUS_GROUPS,
    ServiceRequestStatusDto,
} from 'features/domain/service-request-status';
import { compareTranslationsMaps, Lang } from 'features/lang';

export const compareServiceRequestStatusesByStatusGroups = (
    a: ServiceRequestStatusDto,
    b: ServiceRequestStatusDto,
    lang: Lang,
) => {
    const res =
        SERVICE_REQUEST_STATUS_GROUPS.indexOf(a.statusGroup) -
        SERVICE_REQUEST_STATUS_GROUPS.indexOf(b.statusGroup);
    if (res !== 0) {
        return res;
    }
    return compareTranslationsMaps(a.names, b.names, lang);
};
