import React from 'react';

import {
    MessageOutlined,
    TeamOutlined,
    ToolOutlined,
    UserOutlined,
} from '@ant-design/icons';
import { Form, FormInstance, Input, Segmented } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';
import { useScreenBreakpoints } from 'components/layout';

import {
    ChatFormValues,
    ChatMembersTableSelect,
    ChatType,
} from 'features/domain/chat';
import { ServiceRequestTableSelect } from 'features/domain/service-request';

const TITLE_MAX_LENGTH = 255;

const CHAT_TYPE_ICONS: Record<ChatType, React.ReactNode> = {
    SERVICE_REQUEST: <ToolOutlined />,
    GROUP: <TeamOutlined />,
    PERSONAL: <UserOutlined />,
};

interface UseChatFormItemsProps {
    ns: string;
    form: FormInstance<ChatFormValues>;
    allowedTypes?: ChatType[];
    titleOnly?: boolean;
}

export const useChatFormItems = ({
    ns,
    form,
    allowedTypes = [],
    titleOnly = false,
}: UseChatFormItemsProps): FormProps<ChatFormValues>['formItemsProps'] => {
    const { t } = useTranslation();
    const { isPhone } = useScreenBreakpoints();
    const type: ChatType | undefined = Form.useWatch('type', form);

    const titleItem = {
        field: 'title',
        rules: [
            {
                required: true,
                whitespace: true,
                message: t(`${ns}.fields.title.validation.required`),
            },
            {
                max: TITLE_MAX_LENGTH,
                message: t(`${ns}.fields.title.validation.max`, {
                    max: TITLE_MAX_LENGTH,
                }),
            },
        ],
        children: (
            <Input
                prefix={<MessageOutlined />}
                placeholder={t(`${ns}.fields.title.placeholder`)}
                showCount
                maxLength={TITLE_MAX_LENGTH}
            />
        ),
    };

    if (titleOnly) {
        return { ns, rows: [{ cols: [{ span: 24, items: [titleItem] }] }] };
    }

    const typeItems = {
        SERVICE_REQUEST: [
            {
                field: 'serviceRequestId',
                rules: [
                    {
                        required: true,
                        message: t(
                            `${ns}.fields.serviceRequestId.validation.required`,
                        ),
                    },
                ],
                children: (
                    <ServiceRequestTableSelect
                        multiple={false}
                        placeholder={t(
                            `${ns}.fields.serviceRequestId.placeholder`,
                        )}
                    />
                ),
            },
        ],
        GROUP: [
            titleItem,
            {
                field: 'members',
                rules: [
                    {
                        required: true,
                        message: t(`${ns}.fields.members.validation.required`),
                    },
                ],
                children: (
                    <ChatMembersTableSelect
                        multiple
                        placeholder={t(`${ns}.fields.members.placeholder`)}
                    />
                ),
            },
        ],
        PERSONAL: [
            {
                field: 'member',
                rules: [
                    {
                        required: true,
                        message: t(`${ns}.fields.member.validation.required`),
                    },
                ],
                children: (
                    <ChatMembersTableSelect
                        multiple={false}
                        placeholder={t(`${ns}.fields.member.placeholder`)}
                    />
                ),
            },
        ],
    } satisfies Record<ChatType, unknown[]>;

    return {
        ns,
        rows: [
            {
                cols: [
                    {
                        span: 24,
                        items: [
                            {
                                field: 'type',
                                rules: [{ required: true }],
                                hidden: allowedTypes.length < 2,
                                children: (
                                    <Segmented<ChatType>
                                        block
                                        vertical={isPhone}
                                        options={allowedTypes.map(
                                            (allowedType) => ({
                                                value: allowedType,
                                                icon: CHAT_TYPE_ICONS[
                                                    allowedType
                                                ],
                                                label: t(
                                                    `chats:type.${allowedType}.value`,
                                                ),
                                            }),
                                        )}
                                    />
                                ),
                            },
                            ...(type ? typeItems[type] : []),
                        ],
                    },
                ],
            },
        ],
    };
};
