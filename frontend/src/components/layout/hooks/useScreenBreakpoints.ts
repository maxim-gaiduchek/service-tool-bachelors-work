import { useState } from 'react';

import { Grid, theme } from 'antd';

type ScreenMap = ReturnType<typeof Grid.useBreakpoint>;

export interface UseScreenBreakpoints {
    screens: ScreenMap;
    isMobile: boolean;
    isPhone: boolean;
}

const matchesMinWidth = (width: number): boolean =>
    window.matchMedia(`(min-width: ${width}px)`).matches;

export const useScreenBreakpoints = (): UseScreenBreakpoints => {
    const { token } = theme.useToken();
    const observedScreens = Grid.useBreakpoint();
    const [initialScreens] = useState<ScreenMap>(() => ({
        md: matchesMinWidth(token.screenMD),
        xl: matchesMinWidth(token.screenXL),
    }));
    const screens = Object.keys(observedScreens).length
        ? observedScreens
        : initialScreens;
    return {
        screens,
        isMobile: !screens.xl,
        isPhone: !screens.md,
    };
};
