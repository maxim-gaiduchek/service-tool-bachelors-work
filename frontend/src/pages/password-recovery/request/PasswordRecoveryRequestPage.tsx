import React, { useEffect, useState } from 'react';

import { Card, Result, Space } from 'antd';
import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';

import { useApp } from 'components/antd';
import { LinkButton, SubmitButton } from 'components/buttons';
import { StretchedFlex } from 'components/containers';
import { Form } from 'components/forms';
import { CenteredLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import { useErrorHandler } from 'features/errors';

import {
    passwordRecoveryApi,
    PasswordRecoveryRequestDto,
} from 'features/domain/password-recovery';

import { usePasswordRecoveryRequestFormItems } from './helpers';

import styles from './PasswordRecoveryRequestPage.module.scss';

export const PasswordRecoveryRequestPage: React.FC = () => {
    const { notification } = useApp();
    const { processError } = useErrorHandler();

    const [loading, setLoading] = useState(false);
    const [requestedSuccessfully, setRequestedSuccessfully] = useState(false);
    const [form] = Form.useForm<PasswordRecoveryRequestDto>();

    const { t } = useTranslation('passwordReset', {
        keyPrefix: 'page.request',
    });

    const formItems = usePasswordRecoveryRequestFormItems({
        ns: 'passwordReset:page.request.form',
    });

    const onSubmit = async (dto: PasswordRecoveryRequestDto) => {
        try {
            setLoading(true);

            await passwordRecoveryApi.createRequest(dto);

            setRequestedSuccessfully(true);
            notification.success({
                title: t('success'),
            });
        } catch (e) {
            processError(e, { title: () => t('error') });
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        form.resetFields();
    }, [form, t]);

    return (
        <StretchedFlex byWidth byHeight>
            <DocumentTitle path={[t('title')]} />
            <CenteredLayout>
                <Card className={styles.card} title={t('title')}>
                    {requestedSuccessfully ? (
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
                    ) : (
                        <Form
                            form={form}
                            layout="vertical"
                            disabled={loading}
                            onFinish={onSubmit}
                            autoComplete="on"
                            formItemsProps={formItems}
                        >
                            <Space
                                size="large"
                                vertical
                                style={{ width: '100%' }}
                            >
                                <Link to={PATHS.AUTH.LOGIN}>
                                    {t('backToLogin')}
                                </Link>
                                <SubmitButton loading={loading} block>
                                    {t('submit')}
                                </SubmitButton>
                            </Space>
                        </Form>
                    )}
                </Card>
            </CenteredLayout>
        </StretchedFlex>
    );
};
