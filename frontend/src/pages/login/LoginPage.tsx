import React, { useEffect, useMemo, useState } from 'react';

import { App, Card } from 'antd';
import { PATHS } from 'app/router';
import { useAppConfig } from 'features/app';
import { useAuthentication, UserCredentialsDto } from 'features/auth';
import { useTranslation } from 'react-i18next';
import { Navigate, useLocation } from 'react-router-dom';

import { SubmitButton } from 'components/buttons';
import { StretchedFlex } from 'components/containers';
import { Form, FormProps } from 'components/forms';
import { CenteredLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import { useLoginFormItems } from './helpers';

interface LoginLocationState {
    redirect?: string;
}

const normalizeRedirect = (redirect: string | undefined): string => {
    if (!redirect) {
        return PATHS.ROOT;
    }
    if (
        redirect === PATHS.AUTH.LOGIN ||
        redirect.startsWith(`${PATHS.AUTH.LOGIN}?`) ||
        redirect === PATHS.AUTH.LOGOUT ||
        redirect.startsWith(`${PATHS.AUTH.LOGOUT}?`)
    ) {
        return PATHS.ROOT;
    }
    return redirect;
};

export const LoginPage: React.FC = () => {
    const { authenticated, isInitLoading, login } = useAuthentication();

    const location = useLocation();
    const { notification } = App.useApp();

    const [loading, setLoading] = useState(false);
    const [form] = Form.useForm<UserCredentialsDto>();

    const ns = 'loginPage';
    const { t } = useTranslation();

    const {appTheme} = useAppConfig();

    const redirect = useMemo(() => {
        const state = location.state as LoginLocationState | null;
        return normalizeRedirect(state?.redirect);
    }, [location.state]);

    const loginFormItems: FormProps<UserCredentialsDto>['formItemsProps'] =
        useLoginFormItems({ ns });

    const onSubmit = async (credentials: UserCredentialsDto) => {
        try {
            setLoading(true);
            await login(credentials);
        } catch {
            notification.error({
                title: t(`${ns}.errors.loginFailedTitle`),
                description: t(`${ns}.errors.loginFailedDescription`),
            });
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        form.resetFields();
    }, [form, t]);

    if (isInitLoading) {
        return <LoadingLayout fullScreen />;
    }
    if (authenticated) {
        return <Navigate to={redirect} replace />;
    }
    return (
        <StretchedFlex
            byWidth
            byHeight
            style={{
                backgroundImage: `url(/assets/bg-image-${appTheme}.png)`,
            }}
        >
            <DocumentTitle path={[t(`${ns}.title`)]} />
            <CenteredLayout>
                <Card title={t(`${ns}.title`)} style={{ minWidth: 500 }}>
                    <Form
                        form={form}
                        layout="vertical"
                        disabled={loading}
                        onFinish={onSubmit}
                        autoComplete="on"
                        formItemsProps={loginFormItems}
                    >
                        <SubmitButton loading={loading} block>
                            {t(`${ns}.submit`)}
                        </SubmitButton>
                    </Form>
                </Card>
            </CenteredLayout>
        </StretchedFlex>
    );
};
