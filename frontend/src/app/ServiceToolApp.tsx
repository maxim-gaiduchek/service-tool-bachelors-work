import { ReactQueryDevtools } from '@tanstack/react-query-devtools';
import { BrowserRouter } from 'react-router-dom';

import { App } from 'components/antd';

import { QueryClientProvider } from 'features/api';
import { AntDesignProvider } from 'features/app';
import { AuthenticationProvider } from 'features/auth';
import { registerErrorConfigs } from 'features/errors';
import { LanguageProvider } from 'features/lang';
import { NavigationHistoryProvider } from 'features/navigation';
import { WebsocketProvider } from 'features/websocket';

import { APP_ERROR_CONFIGS } from './errors';
import { Routing } from './router';

registerErrorConfigs(APP_ERROR_CONFIGS);

function ServiceToolApp() {
    return (
        <LanguageProvider>
            <AntDesignProvider>
                <BrowserRouter>
                    <NavigationHistoryProvider>
                        <App>
                            <QueryClientProvider>
                                <AuthenticationProvider>
                                    <WebsocketProvider>
                                        <Routing />
                                        {import.meta.env.DEV && (
                                            <ReactQueryDevtools
                                                initialIsOpen={false}
                                            />
                                        )}
                                    </WebsocketProvider>
                                </AuthenticationProvider>
                            </QueryClientProvider>
                        </App>
                    </NavigationHistoryProvider>
                </BrowserRouter>
            </AntDesignProvider>
        </LanguageProvider>
    );
}

export default ServiceToolApp;
