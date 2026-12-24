import { useTranslation } from 'react-i18next';
import { Route, Routes } from 'react-router-dom';

import { MainLayout } from 'components/layout';
import { SecuredErrorPage } from 'pages/error';

import {
    REFERENCE_DATA_MANAGEMENT_ROLES,
    WORKER_ROLES,
} from 'features/domain/user';

import { lazyPage } from './lazy-page';
import { ProtectedRoute } from './ProtectedRoute';

const AttachmentPage = lazyPage(
    () => import('pages/attachment'),
    'AttachmentPage',
);
const AttachmentsPage = lazyPage(
    () => import('pages/attachment'),
    'AttachmentsPage',
);
const ChatsPage = lazyPage(() => import('pages/chats'), 'ChatsPage');
const CompaniesPage = lazyPage(() => import('pages/company'), 'CompaniesPage');
const CompanyPage = lazyPage(() => import('pages/company'), 'CompanyPage');
const ContactPeoplePage = lazyPage(
    () => import('pages/contact-person'),
    'ContactPeoplePage',
);
const ContactPersonPage = lazyPage(
    () => import('pages/contact-person'),
    'ContactPersonPage',
);
const ContractPage = lazyPage(() => import('pages/contract'), 'ContractPage');
const ContractsPage = lazyPage(() => import('pages/contract'), 'ContractsPage');
const ServiceRequestGeneralDataPage = lazyPage(
    () => import('pages/general-data'),
    'ServiceRequestGeneralDataPage',
);
const UnitGeneralDataPage = lazyPage(
    () => import('pages/general-data'),
    'UnitGeneralDataPage',
);
const LocationPage = lazyPage(() => import('pages/location'), 'LocationPage');
const LocationsPage = lazyPage(() => import('pages/location'), 'LocationsPage');
const LoginPage = lazyPage(() => import('pages/login'), 'LoginPage');
const LogoutPage = lazyPage(() => import('pages/logout'), 'LogoutPage');
const MainPage = lazyPage(() => import('pages/main'), 'MainPage');
const PasswordRecoveryRequestPage = lazyPage(
    () => import('pages/password-recovery'),
    'PasswordRecoveryRequestPage',
);
const PasswordRecoveryResetPage = lazyPage(
    () => import('pages/password-recovery'),
    'PasswordRecoveryResetPage',
);
const RegionPage = lazyPage(() => import('pages/region'), 'RegionPage');
const RegionsPage = lazyPage(() => import('pages/region'), 'RegionsPage');
const UserRegistrationPage = lazyPage(
    () => import('pages/registration'),
    'UserRegistrationPage',
);
const ServiceRequestPage = lazyPage(
    () => import('pages/service-request'),
    'ServiceRequestPage',
);
const ServiceRequestsPage = lazyPage(
    () => import('pages/service-request'),
    'ServiceRequestsPage',
);
const TruckPage = lazyPage(() => import('pages/truck'), 'TruckPage');
const TrucksPage = lazyPage(() => import('pages/truck'), 'TrucksPage');
const UnitPage = lazyPage(() => import('pages/unit'), 'UnitPage');
const UnitsPage = lazyPage(() => import('pages/unit'), 'UnitsPage');
const UserPage = lazyPage(() => import('pages/user'), 'UserPage');
const UserSettingsPage = lazyPage(
    () => import('pages/user'),
    'UserSettingsPage',
);
const WorkerPage = lazyPage(() => import('pages/worker'), 'WorkerPage');
const WorkersPage = lazyPage(() => import('pages/worker'), 'WorkersPage');

export const Routing = () => {
    const { t } = useTranslation('routing', { keyPrefix: 'router' });
    return (
        <Routes>
            <Route
                path="health"
                element={<h1>Hey There!!! The App is Healthy</h1>}
            />

            <Route element={<MainLayout showNavbar={false} imageBg />}>
                <Route path="login" element={<LoginPage />} />

                <Route path="password-recovery">
                    <Route index element={<PasswordRecoveryRequestPage />} />
                    <Route
                        path="reset"
                        element={<PasswordRecoveryResetPage />}
                    />
                </Route>

                <Route path="registration" element={<UserRegistrationPage />} />
            </Route>

            <Route element={<MainLayout showNavbar={false} />}>
                <Route path="logout" element={<LogoutPage />} />
            </Route>

            <Route element={<ProtectedRoute />}>
                <Route element={<MainLayout />}>
                    <Route index element={<MainPage />} />

                    <Route
                        path="*"
                        element={
                            <SecuredErrorPage
                                error="404"
                                title={t('pageNotFound')}
                            />
                        }
                    />

                    <Route path="communications">
                        <Route path="chats">
                            <Route index element={<ChatsPage />} />
                            <Route path=":chatId" element={<ChatsPage />} />
                        </Route>
                    </Route>

                    <Route path="users">
                        <Route index element={<UserPage />} />
                        <Route path=":userId" element={<UserPage />} />
                        <Route
                            path=":userId/settings"
                            element={<UserSettingsPage />}
                        />
                    </Route>

                    <Route path="service">
                        <Route path="requests">
                            <Route index element={<ServiceRequestsPage />} />
                            <Route
                                path=":serviceRequestId"
                                element={<ServiceRequestPage />}
                            />
                        </Route>

                        <Route path="workers">
                            <Route path=":workerId" element={<WorkerPage />} />
                            <Route
                                element={
                                    <ProtectedRoute
                                        allowedRoles={WORKER_ROLES}
                                    />
                                }
                            >
                                <Route index element={<WorkersPage />} />
                            </Route>
                        </Route>
                    </Route>

                    <Route path="companies">
                        <Route
                            element={
                                <ProtectedRoute allowedRoles={WORKER_ROLES} />
                            }
                        >
                            <Route index element={<CompaniesPage />} />
                        </Route>

                        <Route path=":companyId" element={<CompanyPage />} />

                        <Route path="contact-people">
                            <Route
                                element={
                                    <ProtectedRoute
                                        allowedRoles={WORKER_ROLES}
                                    />
                                }
                            >
                                <Route index element={<ContactPeoplePage />} />
                            </Route>
                            <Route
                                path=":contactPersonId"
                                element={<ContactPersonPage />}
                            />
                        </Route>

                        <Route path="contracts">
                            <Route index element={<ContractsPage />} />
                            <Route
                                path=":contractId"
                                element={<ContractPage />}
                            />
                        </Route>
                    </Route>

                    <Route path="units">
                        <Route index element={<UnitsPage />} />
                        <Route path=":unitId" element={<UnitPage />} />
                    </Route>

                    <Route path="trucks">
                        <Route index element={<TrucksPage />} />
                        <Route path=":truckId" element={<TruckPage />} />

                        <Route path="attachments">
                            <Route index element={<AttachmentsPage />} />
                            <Route
                                path=":attachmentId"
                                element={<AttachmentPage />}
                            />
                        </Route>
                    </Route>

                    <Route path="regions">
                        <Route
                            element={
                                <ProtectedRoute allowedRoles={WORKER_ROLES} />
                            }
                        >
                            <Route index element={<RegionsPage />} />
                        </Route>

                        <Route path=":regionId" element={<RegionPage />} />
                    </Route>

                    <Route path="locations">
                        <Route
                            element={
                                <ProtectedRoute allowedRoles={WORKER_ROLES} />
                            }
                        >
                            <Route index element={<LocationsPage />} />
                        </Route>

                        <Route path=":locationId" element={<LocationPage />} />
                    </Route>

                    <Route
                        path="settings"
                        element={
                            <ProtectedRoute
                                allowedRoles={REFERENCE_DATA_MANAGEMENT_ROLES}
                            />
                        }
                    >
                        <Route path="units" element={<UnitGeneralDataPage />} />
                        <Route
                            path="requests"
                            element={<ServiceRequestGeneralDataPage />}
                        />
                    </Route>
                </Route>
            </Route>
        </Routes>
    );
};
