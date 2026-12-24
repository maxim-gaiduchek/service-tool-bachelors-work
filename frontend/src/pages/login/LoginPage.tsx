import React, { useEffect, useMemo, useState } from 'react';

import { App, Card, Space } from 'antd';
import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { Link, Navigate, useLocation } from 'react-router-dom';

import { SubmitButton } from 'components/buttons';
import { StretchedFlex } from 'components/containers';
import { Form, FormProps } from 'components/forms';
import { CenteredLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import { useAuthentication, UserCredentialsDto } from 'features/auth';

import { useLoginFormItems } from './helpers';

import styles from './LoginPage.module.scss';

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

    const { t } = useTranslation('login', { keyPrefix: 'page' });

    const redirect = useMemo(() => {
        const state = location.state as LoginLocationState | null;
        return normalizeRedirect(state?.redirect);
    }, [location.state]);

    const loginFormItems: FormProps<UserCredentialsDto>['formItemsProps'] =
        useLoginFormItems({ ns: 'login:page.form' });

    const onSubmit = async (credentials: UserCredentialsDto) => {
        try {
            setLoading(true);
            await login(credentials);
        } catch {
            notification.error({
                title: t('errors.loginFailedTitle'),
                description: t('errors.loginFailedDescription'),
            });
        } finally {
            setLoading(false);
        }
    };

    const formRendered = !isInitLoading && !authenticated;
    useEffect(() => {
        if (formRendered) {
            form.resetFields();
        }
    }, [form, t, formRendered]);

    if (isInitLoading) {
        return <LoadingLayout fullScreen />;
    }
    if (authenticated) {
        return <Navigate to={redirect} replace />;
    }
    return (
        <StretchedFlex byWidth byHeight>
            <DocumentTitle path={[t('title')]} />
            <CenteredLayout>
                <Card className={styles.card} title={t('title')}>
                    <Form
                        form={form}
                        layout="vertical"
                        disabled={loading}
                        onFinish={onSubmit}
                        autoComplete="on"
                        formItemsProps={loginFormItems}
                    >
                        <Space size="large" vertical style={{ width: '100%' }}>
                            <Link to={PATHS.AUTH.PASSWORD_RECOVERY_REQUEST}>
                                {t('passwordRecovery')}
                            </Link>
                            <SubmitButton loading={loading} block>
                                {t('form.submit')}
                            </SubmitButton>
                        </Space>
                    </Form>
                </Card>
            </CenteredLayout>
        </StretchedFlex>
    );
};
