import { buildUserName, UserName } from 'features/domain/user';
import { useLanguageConfig } from 'features/lang';

export const useUserName = (user: UserName | undefined) => {
    const { lang } = useLanguageConfig();
    return buildUserName(user, lang);
};
