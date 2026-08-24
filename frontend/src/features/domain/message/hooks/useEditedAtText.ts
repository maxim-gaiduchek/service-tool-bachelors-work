import { useTranslation } from 'react-i18next';

import dayjs from 'features/dates';

import { ChatMessage } from 'features/domain/message';

export const useEditedAtText = (message: ChatMessage | undefined) => {
    const { t } = useTranslation('chats');

    if (!message || !('editedAt' in message)) {
        return undefined;
    }

    const { editedAt } = message;

    if (!editedAt) {
        return undefined;
    }

    const dateValue = dayjs(editedAt);
    const today = dayjs();
    const yesterday = today.subtract(1, 'day');

    const editedAtTime = dateValue.format('LT');

    if (dateValue.isSame(today, 'day')) {
        return t('page.root.message.item.editedAt', {
            editedAtDate: t('date.todayLower'),
            editedAtTime,
        });
    }

    if (dateValue.isSame(yesterday, 'day')) {
        return t('page.root.message.item.editedAt', {
            editedAtDate: t('date.yesterdayLower'),
            editedAtTime,
        });
    }

    return t('page.root.message.item.editedAt', {
        editedAtDate: dateValue.format('L'),
        editedAtTime,
    });
};
