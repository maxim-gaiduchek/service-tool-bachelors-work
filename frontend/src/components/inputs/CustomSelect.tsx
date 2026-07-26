import React, { useMemo } from 'react';

import { Select, SelectProps } from 'antd';
import { IdDto, isIdDto } from 'features/common';

export type CustomSelectValueType = 'number' | 'idDto';

type CustomSelectSingleValue = number | IdDto | undefined;
type CustomSelectMultipleValue = number[] | IdDto[] | undefined;

type CustomSelectValue = CustomSelectSingleValue | CustomSelectMultipleValue;

interface BaseCustomSelectProps<T> extends Omit<
    SelectProps<T>,
    'value' | 'onChange' | 'mode'
> {
    valueType?: CustomSelectValueType;
    multiple?: boolean;
}

export interface CustomSelectSingleProps extends BaseCustomSelectProps<number> {
    multiple?: false;
    value?: number | IdDto;
    onChange?: (value: number | IdDto | undefined) => void;
}

export interface CustomSelectMultipleProps extends BaseCustomSelectProps<
    number[]
> {
    multiple: true;
    value?: number[] | IdDto[];
    onChange?: (value: number[] | IdDto[] | undefined) => void;
}

export type CustomSelectProps =
    | CustomSelectSingleProps
    | CustomSelectMultipleProps;

const normalizeToPrimitiveValue = (
    value: CustomSelectValue,
    multiple: boolean,
): number | number[] | undefined => {
    if (value === undefined) {
        return multiple ? [] : undefined;
    }
    if (multiple) {
        if (!Array.isArray(value)) {
            return [];
        }
        return value
            .map((item) => {
                if (typeof item === 'number') {
                    return item;
                }
                if (isIdDto(item)) {
                    return item.id;
                }
                return undefined;
            })
            .filter((item): item is number => typeof item === 'number');
    }
    if (typeof value === 'number') {
        return value;
    }
    if (isIdDto(value)) {
        return value.id;
    }
    return undefined;
};

const mapFromPrimitiveValue = (
    value: number | number[] | undefined,
    valueType: CustomSelectValueType,
    multiple: boolean,
): CustomSelectValue => {
    if (multiple) {
        const ids = Array.isArray(value) ? value : [];
        if (valueType === 'idDto') {
            return ids.map((id) => ({ id }));
        }
        return ids;
    }
    if (typeof value !== 'number') {
        return undefined;
    }
    if (valueType === 'idDto') {
        return { id: value };
    }
    return value;
};

export const CustomSelect: React.FC<CustomSelectProps> = ({
    value,
    onChange,
    valueType = 'number',
    multiple = false,
    ...selectProps
}) => {
    const normalizedValue = useMemo(
        () => normalizeToPrimitiveValue(value, multiple),
        [value, multiple],
    );
    const handleChange = (nextValue: number | number[]) => {
        const mappedValue = mapFromPrimitiveValue(
            nextValue,
            valueType,
            multiple,
        );
        if (multiple) {
            (onChange as CustomSelectMultipleProps['onChange'])?.(
                mappedValue as number[] | IdDto[] | undefined,
            );
        } else {
            (onChange as CustomSelectSingleProps['onChange'])?.(
                mappedValue as number | IdDto | undefined,
            );
        }
    };
    if (multiple) {
        return (
            <Select
                mode="multiple"
                value={normalizedValue as number[] | undefined}
                onChange={handleChange}
                {...(selectProps as SelectProps<number[]>)}
            />
        );
    }
    return (
        <Select
            value={normalizedValue as number | undefined}
            onChange={handleChange}
            {...(selectProps as SelectProps<number>)}
        />
    );
};
