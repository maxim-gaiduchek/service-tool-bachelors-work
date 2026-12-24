import React from 'react';

import { TeamOutlined } from '@ant-design/icons';

import {
    EntityTableSelect,
    EntityTableSelectMultipleProps,
    EntityTableSelectProps,
    EntityTableSelectSingleProps,
} from 'components/inputs';

import { useLanguageConfig } from 'features/lang';

import { useChatMembersTableSelectModal } from 'features/domain/chat';
import { buildUserName, isUserDto, UserDto } from 'features/domain/user';

export type ChatMembersTableSelectProps = Omit<
    EntityTableSelectProps<UserDto>,
    | 'isEntity'
    | 'getEntityLabel'
    | 'useEntityTableSelectModal'
    | 'useEntitiesQueryByIds'
    | 'prefix'
    | 'valueType'
>;

export const ChatMembersTableSelect: React.FC<ChatMembersTableSelectProps> = ({
    multiple,
    value,
    onChange,
    ...props
}) => {
    const { lang } = useLanguageConfig();

    const selectProps = multiple
        ? ({
              ...props,
              multiple: true,
              value: value as EntityTableSelectMultipleProps<UserDto>['value'],
              onChange:
                  onChange as EntityTableSelectMultipleProps<UserDto>['onChange'],
          } as EntityTableSelectMultipleProps<UserDto>)
        : ({
              ...props,
              multiple: false,
              value: value as EntityTableSelectSingleProps<UserDto>['value'],
              onChange:
                  onChange as EntityTableSelectSingleProps<UserDto>['onChange'],
          } as EntityTableSelectSingleProps<UserDto>);

    return (
        <EntityTableSelect<UserDto>
            {...selectProps}
            valueType="entity"
            isEntity={isUserDto}
            getEntityLabel={(user) => buildUserName(user, lang)}
            useEntityTableSelectModal={useChatMembersTableSelectModal}
            prefix={<TeamOutlined />}
        />
    );
};
