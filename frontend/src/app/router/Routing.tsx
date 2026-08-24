import { useTranslation } from 'react-i18next';
import { Route, Routes } from 'react-router-dom';

import { MainLayout } from 'components/layout';
import {
    CompaniesPage,
    CompanyPage,
    ContactPeoplePage,
    ContactPersonPage,
    ContractPage,
    ContractsPage,
    ForkliftComponentPage,
    ForkliftComponentsPage,
    ForkliftPage,
    ForkliftsPage,
    LocationPage,
    LocationsPage,
    LoginPage,
    LogoutPage,
    MainPage,
    RegionPage,
    RegionsPage,
    SecuredErrorPage,
    ServiceRequestGeneralDataPage,
    ServiceRequestPage,
    ServiceRequestsPage,
    UnitGeneralDataPage,
    UnitPage,
    UnitsPage,
    UserPage,
    UserSettingsPage,
    WorkerPage,
    WorkersPage,
} from 'pages';
import { ChatsPage } from 'pages/chats';

import { ProtectedRoute } from './ProtectedRoute';

export const Routing = () => {
    const { t } = useTranslation();
    const ns = 'router';
    return (
        <Routes>
            <Route
                path="health"
                element={<h1>Hey There!!! The App is Healthy</h1>}
            />

            <Route element={<MainLayout showNavbar={false} />}>
                <Route path="login" element={<LoginPage />} />
                <Route path="logout" element={<LogoutPage />} />
            </Route>

            <Route element={<ProtectedRoute />}>
                <Route index element={<MainPage />} />

                <Route element={<MainLayout />}>
                    <Route
                        path="*"
                        element={
                            <SecuredErrorPage
                                error="404"
                                title={t(`${ns}.pageNotFound`)}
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
                                        allowedRoles={[
                                            'ROLE_ADMIN',
                                            'ROLE_SERVICE_MANAGER',
                                            'ROLE_SERVICE_COORDINATOR',
                                        ]}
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
                                <ProtectedRoute
                                    allowedRoles={[
                                        'ROLE_ADMIN',
                                        'ROLE_SERVICE_MANAGER',
                                        'ROLE_SERVICE_COORDINATOR',
                                    ]}
                                />
                            }
                        >
                            <Route index element={<CompaniesPage />} />
                        </Route>

                        <Route path=":companyId" element={<CompanyPage />} />

                        <Route path="contact-people">
                            <Route
                                element={
                                    <ProtectedRoute
                                        allowedRoles={[
                                            'ROLE_ADMIN',
                                            'ROLE_SERVICE_MANAGER',
                                            'ROLE_SERVICE_COORDINATOR',
                                        ]}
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

                    <Route path="forklifts">
                        <Route index element={<ForkliftsPage />} />
                        <Route path=":forkliftId" element={<ForkliftPage />} />

                        <Route path="attachments">
                            <Route index element={<ForkliftComponentsPage />} />
                            <Route
                                path=":forkliftComponentId"
                                element={<ForkliftComponentPage />}
                            />
                        </Route>
                    </Route>

                    <Route path="regions">
                        <Route
                            element={
                                <ProtectedRoute
                                    allowedRoles={[
                                        'ROLE_ADMIN',
                                        'ROLE_SERVICE_COORDINATOR',
                                        'ROLE_SERVICE_MANAGER',
                                    ]}
                                />
                            }
                        >
                            <Route index element={<RegionsPage />} />
                        </Route>

                        <Route path=":regionId" element={<RegionPage />} />
                    </Route>

                    <Route path="locations">
                        <Route
                            element={
                                <ProtectedRoute
                                    allowedRoles={[
                                        'ROLE_ADMIN',
                                        'ROLE_SERVICE_COORDINATOR',
                                        'ROLE_SERVICE_MANAGER',
                                    ]}
                                />
                            }
                        >
                            <Route index element={<LocationsPage />} />
                        </Route>

                        <Route path=":locationId" element={<LocationPage />} />
                    </Route>

                    <Route
                        path="settings"
                        element={
                            <ProtectedRoute allowedRoles={['ROLE_ADMIN']} />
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
