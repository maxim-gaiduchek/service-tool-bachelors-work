import { ChatDto, ChatType } from 'features/domain/chat';
import {
    BasePageDto,
    BaseSearchParams,
    BaseSortVariant,
} from 'features/search';

export type ChatsSortVariant =
    | 'title'
    | 'type'
    | 'closed'
    | BaseSortVariant;

export interface ChatsSearchParams extends BaseSearchParams<ChatsSortVariant> {
    title?: string,
    types?: ChatType[];
    closed?: boolean;
}

export interface ChatsPageDto extends BasePageDto {
    chats: ChatDto[];
}
