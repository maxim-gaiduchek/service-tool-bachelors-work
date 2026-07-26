import { useState } from 'react';

import { MoonOutlined, SunOutlined } from '@ant-design/icons';
import { Switch } from 'antd';
import { useAppConfig } from 'features/app';

export const ThemeSwitch = () => {
    const { appTheme, setAppTheme } = useAppConfig();
    const [checked, setChecked] = useState(appTheme === 'dark');

    const onSwitchChange = (value: boolean) => {
        setAppTheme(value ? 'dark' : 'light');
        setChecked(value);
    };

    return (
        <Switch
            checked={checked}
            onChange={onSwitchChange}
            checkedChildren={<MoonOutlined />}
            unCheckedChildren={<SunOutlined />}
        />
    );
};
