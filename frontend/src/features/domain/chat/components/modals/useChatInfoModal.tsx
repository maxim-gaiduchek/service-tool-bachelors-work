import {
    CalendarOutlined,
    EditOutlined,
    LockOutlined,
    MessageOutlined,
    TagOutlined,
    TeamOutlined,
    ToolOutlined,
    UnlockOutlined,
} from '@ant-design/icons';
import { Button } from 'antd';
import { useTranslation } from 'react-i18next';

import { InfoList } from 'components/containers';
import { useModal } from 'components/modal';

import { useUser } from 'features/auth';
import dayjs from 'features/dates';

import {
    ChatAvatar,
    ChatDto,
    ChatTitle,
    useChatUpdateModal,
} from 'features/domain/chat';
import { ServiceRequestLink } from 'features/domain/service-request';
import { compareUsers, UserBadge } from 'features/domain/user';

import styles from './ChatModals.module.scss';

interface UseChatInfoModalProps {
    chat: ChatDto;
}

export const useChatInfoModal = ({ chat }: UseChatInfoModalProps) => {
    const { t } = useTranslation('chats', { keyPrefix: 'modal.info' });
    const { t: tChats } = useTranslation('chats');
    const { user } = useUser();

    const updateModal = useChatUpdateModal({ chat });
    const editable = chat.type === 'GROUP' && !chat.closed;

    const items = [
        {
            icon: <TagOutlined />,
            title: t('fields.type'),
            value: tChats(`type.${chat.type}.name`),
        },
        ...(chat.type === 'GROUP'
            ? [
                  {
                      icon: <MessageOutlined />,
                      title: t('fields.title'),
                      value: chat.title,
                  },
              ]
            : []),
        ...(chat.serviceRequestId
            ? [
                  {
                      icon: <ToolOutlined />,
                      title: t('fields.serviceRequest'),
                      value: (
                          <ServiceRequestLink
                              requestId={chat.serviceRequestId}
                          />
                      ),
                  },
              ]
            : []),
        {
            icon: chat.closed ? <LockOutlined /> : <UnlockOutlined />,
            title: t('fields.status'),
            value: t(chat.closed ? 'status.closed' : 'status.open'),
        },
        {
            icon: <CalendarOutlined />,
            title: t('fields.createdAt'),
            value: dayjs(chat.createdAt).format('L LT'),
        },
        {
            icon: <TeamOutlined />,
            title: t('fields.members', { count: chat.members.length }),
            fullWidth: true,
            value: [...chat.members]
                .sort(({ user: a }, { user: b }) => compareUsers(a, b))
                .map(({ id, user: chatUser }) => (
                    <span key={id}>
                        <UserBadge user={chatUser} />
                        {user?.id === chatUser.id && ` · ${t('you')}`}
                    </span>
                )),
        },
    ];

    const infoModal = useModal({
        title: t('title'),
        destroyOnHidden: true,
        cancelText: t('close'),
        cancelButtonProps: { type: 'primary' },
        footer: (_, { CancelBtn }) => (
            <div className={styles.footer}>
                {editable && (
                    <Button
                        icon={<EditOutlined />}
                        onClick={() => updateModal.show()}
                    >
                        {t('edit')}
                    </Button>
                )}
                <CancelBtn />
            </div>
        ),
        children: (
            <div className={styles.info}>
                <div className={styles.infoHeader}>
                    <ChatAvatar chat={chat} />
                    <ChatTitle chat={chat} fullInfo />
                </div>
                <InfoList items={items} />
            </div>
        ),
    });

    return {
        ...infoModal,
        modal: (
            <>
                {infoModal.modal}
                {updateModal.modal}
            </>
        ),
    };
};
