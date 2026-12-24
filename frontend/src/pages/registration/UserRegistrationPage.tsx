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
    userRegistrationApi,
    UserRegistrationDto,
} from 'features/domain/registration';

import { useUserRegistrationFormItems } from './helpers';

import styles from './UserRegistrationPage.module.scss';

interface UserRegistrationForm extends Pick<UserRegistrationDto, 'password'> {
    login: string;
    passwordConfirmation: string;
}

export const UserRegistrationPage: React.FC = () => {
    const { notification } = useApp();
    const { processError } = useErrorHandler();
    const [searchParams] = useSearchParams();
    const token = searchParams.get('t');

    const [initLoading, setInitLoading] = useState(() => Boolean(token));
    const [requestInfoValid, setRequestInfoValid] = useState(false);
    const [submitLoading, setSubmitLoading] = useState(false);
    const [registrationSuccess, setRegistrationSuccess] = useState(false);
    const [form] = Form.useForm<UserRegistrationForm>();

    const { t } = useTranslation('registration', {
        keyPrefix: 'page.userRegistration',
    });

    const formItems = useUserRegistrationFormItems({
        ns: 'registration:page.userRegistration.form',
    });

    const onSubmit = async ({ password }: UserRegistrationForm) => {
        try {
            setSubmitLoading(true);

            const dto: UserRegistrationDto = {
                token: token!,
                password,
            };

            await userRegistrationApi.registerUser(dto);

            setRegistrationSuccess(true);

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
        userRegistrationApi
            .getRegistrationInfo({ token })
            .then(({ auth: { login } }) => {
                setRequestInfoValid(true);
                form.setFieldsValue({ login });
            })
            .catch(() => setRequestInfoValid(false))
            .finally(() => setInitLoading(false));
    }, [form, token]);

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

                    {token && requestInfoValid && registrationSuccess && (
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

                    {token && requestInfoValid && !registrationSuccess && (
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
