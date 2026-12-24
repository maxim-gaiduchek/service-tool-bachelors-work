import { isContractEnded } from 'features/domain/contract';
import { ModelReferenceDto, toModelReferenceDto } from 'features/domain/model';
import {
    HistoryUnitBaseInfoDto,
    UNIT_TYPES,
    UnitBaseInfoDto,
    UnitDto,
    UnitModelValue,
    UnitTitleInfo,
    UnitType,
} from 'features/domain/unit';

export const unitTypesComparator = (a: UnitType, b: UnitType) =>
    UNIT_TYPES.indexOf(a) - UNIT_TYPES.indexOf(b);

export const toTypeToUnitsMap = (
    units: (UnitDto | UnitBaseInfoDto)[] = [],
): Map<UnitType, (UnitDto | UnitBaseInfoDto)[]> => {
    const map = new Map<UnitType, (UnitDto | UnitBaseInfoDto)[]>();
    units.forEach((unit) => {
        const list = map.get(unit.type) ?? [];
        list.push(unit);
        map.set(unit.type, list);
    });
    return map;
};

export const getUnitModelName = (model?: UnitModelValue | null) =>
    typeof model === 'string' ? model : (model?.name ?? '');

export const isUnitModelDeleted = (model?: UnitModelValue | null) =>
    typeof model === 'object' && model !== null && !!model.deleted;

export const formatUnitTitle = ({ model, serialNumber }: UnitTitleInfo) =>
    `${getUnitModelName(model)} #${serialNumber ?? ''}`;

const isUnitModelObject = (
    value: unknown,
): value is UnitBaseInfoDto['model'] => {
    if (typeof value !== 'object' || value === null) {
        return false;
    }
    const model = value as Partial<UnitBaseInfoDto['model']>;
    return typeof model.id === 'number' && typeof model.name === 'string';
};

const hasUnitBaseFields = (value: unknown) => {
    if (typeof value !== 'object' || value === null) {
        return false;
    }
    const unit = value as Partial<HistoryUnitBaseInfoDto>;
    return (
        typeof unit.id === 'number' &&
        typeof unit.serialNumber === 'string' &&
        typeof unit.type === 'string' &&
        typeof unit.deleted === 'boolean'
    );
};

export const isUnitBaseInfoDto = (value: unknown): value is UnitBaseInfoDto =>
    hasUnitBaseFields(value) &&
    isUnitModelObject((value as Partial<UnitBaseInfoDto>).model);

export const isHistoryUnitBaseInfoDto = (
    value: unknown,
): value is HistoryUnitBaseInfoDto => {
    if (!hasUnitBaseFields(value)) {
        return false;
    }
    const { model } = value as Partial<HistoryUnitBaseInfoDto>;
    return typeof model === 'string' || isUnitModelObject(model);
};

export const isUnitDto = (value: unknown): value is UnitDto => {
    if (!isUnitBaseInfoDto(value)) {
        return false;
    }
    const unit = value as Partial<UnitDto>;
    return (
        typeof unit.yearOfProduction === 'number' &&
        typeof unit.description === 'string' &&
        typeof unit.manufacturer === 'object' &&
        unit.manufacturer !== null &&
        typeof unit.equipmentType === 'object' &&
        unit.equipmentType !== null &&
        typeof unit.location === 'object' &&
        unit.location !== null
    );
};

export const toUnitWriteDto = <T extends { model: ModelReferenceDto }>(
    values: T,
): T => {
    const dto = { ...values, model: toModelReferenceDto(values.model) };
    delete (dto as { manufacturer?: unknown }).manufacturer;
    return dto;
};

export const toUnitCopyValues = <T extends UnitDto>(unit: T): Partial<T> => ({
    ...unit,
    serialNumber: undefined,
    contract:
        unit.contract && !isContractEnded(unit.contract)
            ? unit.contract
            : undefined,
});
