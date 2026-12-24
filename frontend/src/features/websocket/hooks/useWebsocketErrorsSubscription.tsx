import { useUser } from 'features/auth';
import { ErrorDto, useErrorHandler } from 'features/errors';

import { useWebsocketSubscription } from './useWebsocketSubscription';

export const useWebsocketErrorsSubscription = (): void => {
    const { user } = useUser();
    const { processErrorDto } = useErrorHandler();

    useWebsocketSubscription<ErrorDto>(
        user ? `/users/${user.id}/errors` : undefined,
        (errorDto) => processErrorDto(errorDto),
    );
};
