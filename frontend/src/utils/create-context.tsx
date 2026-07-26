import React from 'react';

interface CreateContextProps<T> {
    value?: T;
    contextDebugName?: string;
}

export const createContext = <T,>({
    value,
    contextDebugName,
}: CreateContextProps<T> = {}) => {
    const context = React.createContext<T | undefined>(value);
    const useContext = () => {
        const contextValue = React.useContext<T | undefined>(context);
        if (!contextValue) {
            throw new Error(`error in ${contextDebugName}`);
        }
        return contextValue;
    };
    return [useContext, context.Provider] as const;
};
