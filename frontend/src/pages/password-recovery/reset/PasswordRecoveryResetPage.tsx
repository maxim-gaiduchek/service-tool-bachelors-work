import React, { useEffect, useState } from 'react';

import { Card, Result } from 'antd';
import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { useSearchParams } from 'react-router-dom';

import { useApp } from 'components/antd';
import { LinkButton, SubmitButton } from 'components/buttons';
import { StretchedFlex } from 'components/containers';
import { Form } from 'components/forms';
import { CenteredLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import { useErrorHandler } from 'features/errors';

import {
    passwordRecoveryApi,
    PasswordRecoveryPasswordDto,
} from 'features/domain/password-recovery';

import { usePasswordRecoveryResetFormItems } from './helpers';

import styles from './PasswordRecoveryResetPage.module.scss';

export const PasswordRecoveryResetPage: React.FC = () => {
    const { notification } = useApp();
    const { processError } = useErrorHandler();
    const [searchParams] = useSearchParams();
    const token = searchParams.get('t');

    const [initLoading, setInitLoading] = useState(() => Boolean(token));
    const [requestInfoValid, setRequestInfoValid] = useState(false);
    const [submitLoading, setSubmitLoading] = useState(false);
    const [resetSuccess, setResetSuccess] = useState(false);
    const [form] = Form.useForm<PasswordRecoveryPasswordDto>();

    const { t } = useTranslation('passwordReset', {
        keyPrefix: 'page.reset',
    });

    const formItems = usePasswordRecoveryResetFormItems({
        ns: 'passwordReset:page.reset.form',
    });

    const onSubmit = async ({ password }: PasswordRecoveryPasswordDto) => {
        try {
            setSubmitLoading(true);

            await passwordRecoveryApi.resetPassword({
                token: token!,
                password,
            });

            setResetSuccess(true);

            notification.success({
                title: t('success'),
            });
        } catch (e) {
            processError(e, { title: () => t('error') });
        } finally {
            setSubmitLoading(false);
        }
    };

    useEffect(() => {
        if (!token) {
            return;
        }
        passwordRecoveryApi
            .getRequestInfo({ token })
            .then(({ valid }) => setRequestInfoValid(valid))
            .catch(() => setRequestInfoValid(false))
            .finally(() => setInitLoading(false));
    }, [token]);

    useEffect(() => {
        form.resetFields();
    }, [form, t]);

    if (initLoading) {
        return <LoadingLayout />;
    }
    return (
        <StretchedFlex byWidth byHeight>
            <DocumentTitle path={[t('title')]} />
            <CenteredLayout>
                <Card className={styles.card} title={t('title')}>
                    {(!token || !requestInfoValid) && (
                        <Result
                            status="error"
                            title={t('invalidToken.title')}
                            subTitle={t('invalidToken.description')}
                            extra={
                                <LinkButton
                                    type="primary"
                                    block
                                    to={PATHS.AUTH.LOGIN}
                                >
                                    {t('invalidToken.backToLogin')}
                                </LinkButton>
                            }
                        />
                    )}

                    {token && requestInfoValid && resetSuccess && (
                        <Result
                            status="success"
                            title={t('result.title')}
                            subTitle={t('result.description')}
                            extra={
                                <LinkButton
                                    type="primary"
                                    block
                                    to={PATHS.AUTH.LOGIN}
                                >
                                    {t('result.backToLogin')}
                                </LinkButton>
                            }
                        />
                    )}

                    {token && requestInfoValid && !resetSuccess && (
                        <Form
                            form={form}
                            layout="vertical"
                            disabled={submitLoading}
                            onFinish={onSubmit}
                            autoComplete="on"
                            formItemsProps={formItems}
                        >
                            <SubmitButton loading={submitLoading} block>
                                {t('submit')}
                            </SubmitButton>
                        </Form>
                    )}
                </Card>
            </CenteredLayout>
        </StretchedFlex>
    );
};
