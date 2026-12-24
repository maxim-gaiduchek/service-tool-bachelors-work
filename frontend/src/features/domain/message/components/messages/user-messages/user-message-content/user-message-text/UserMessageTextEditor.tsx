import React, { useMemo, useState } from 'react';

import { CheckOutlined, CloseOutlined } from '@ant-design/icons';
import { Button, Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { joinClassNames } from 'utils/class-names';

import styles from './UserMessageText.module.scss';

interface UserMessageTextEditorProps {
    initialValue: string;
    isOwn: boolean;
    onSave: (content: string) => void;
    onCancel: () => void;
}

export const UserMessageTextEditor: React.FC<UserMessageTextEditorProps> = ({
    initialValue,
    isOwn,
    onSave,
    onCancel,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.item.edit',
    });
    const [value, setValue] = useState(initialValue);
    const isTouchDevice = useMemo(
        () => window.matchMedia('(pointer: coarse)').matches,
        [],
    );

    return (
        <div className={joinClassNames(styles.editor, isOwn && styles.editorOwn)}>
            <Input.TextArea
                autoFocus
                autoSize={{ minRows: 1, maxRows: 8 }}
                value={value}
                onChange={(event) => setValue(event.target.value)}
                onFocus={(event) =>
                    event.target.setSelectionRange(
                        event.target.value.length,
                        event.target.value.length,
                    )
                }
                onKeyDown={(event) => {
                    if (event.key === 'Escape') {
                        event.preventDefault();
                        onCancel();
                        return;
                    }
                    if (
                        !isTouchDevice &&
                        event.key === 'Enter' &&
                        !event.shiftKey &&
                        !event.nativeEvent.isComposing
                    ) {
                        event.preventDefault();
                        onSave(value);
                    }
                }}
                variant="borderless"
                className={styles.editorInput}
            />
            <div className={styles.editorFooter}>
                {!isTouchDevice && (
                    <span className={styles.editorHint}>{t('hint')}</span>
                )}
                <div className={styles.editorActions}>
                    <Button
                        size="small"
                        type="text"
                        icon={<CloseOutlined />}
                        onClick={onCancel}
                        className={styles.editorCancel}
                    >
                        {t('cancel')}
                    </Button>
                    <Button
                        size="small"
                        icon={<CheckOutlined />}
                        onClick={() => onSave(value)}
                        className={styles.editorSave}
                    >
                        {t('save')}
                    </Button>
                </div>
            </div>
        </div>
    );
};
