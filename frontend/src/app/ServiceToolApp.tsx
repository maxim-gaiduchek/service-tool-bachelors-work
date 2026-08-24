import { ReactQueryDevtools } from '@tanstack/react-query-devtools';
import { BrowserRouter } from 'react-router-dom';

import { App } from 'components/antd';

import { QueryClientProvider } from 'features/api';
import { AntDesignProvider } from 'features/app';
import { AuthenticationProvider } from 'features/auth';
import { LanguageProvider } from 'features/lang';
import { WebsocketProvider } from 'features/websocket';

import { Routing } from './router';

function ServiceToolApp() {
    return (
        <LanguageProvider>
            <AntDesignProvider>
                <App>
                    <BrowserRouter>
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
                    </BrowserRouter>
                </App>
            </AntDesignProvider>
        </LanguageProvider>
    );
}

export default ServiceToolApp;
