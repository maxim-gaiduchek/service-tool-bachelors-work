import {
    alreadyExistsErrorFields,
    ErrorConfig,
    errorIdValues,
    errorNameValues,
    renderErrorParam,
} from 'features/errors';

import {
    ManufacturerBadge,
    ManufacturerErrorParamDto,
} from 'features/domain/manufacturer';
import { ModelBadge, ModelErrorParamDto } from 'features/domain/model';
import { UnitType, UnitTypeBadge } from 'features/domain/unit';

const renderModel = (param?: ModelErrorParamDto) =>
    renderErrorParam(param, ({ id, name, deleted }) => (
        <ModelBadge model={{ name: name ?? `#${id}`, deleted }} />
    ));

const renderManufacturer = (param?: ManufacturerErrorParamDto) =>
    renderErrorParam(param, ({ id, name, deleted }) => (
        <ManufacturerBadge manufacturer={{ name: name ?? `#${id}`, deleted }} />
    ));

export const modelErrorConfigs: ErrorConfig[] = [
    {
        codes: 'ROOT-MODL-001',
        values: errorIdValues,
    },
    {
        codes: 'ROOT-MODL-002',
        values: errorNameValues,
        components: ({ param }) => ({
            manufacturer: renderManufacturer(
                param<ManufacturerErrorParamDto>(1),
            ),
        }),
        fields: alreadyExistsErrorFields('name'),
    },
    {
        codes: 'ROOT-MODL-003',
        components: ({ param, value }) => ({
            model: renderModel(param<ModelErrorParamDto>(0)),
            unitType: renderErrorParam(
                value(1) as UnitType | undefined,
                (unitType) => <UnitTypeBadge unitType={unitType} />,
            ),
        }),
    },
    {
        codes: 'ROOT-MODL-004',
        components: ({ param }) => ({
            model: renderModel(param<ModelErrorParamDto>(0)),
            manufacturer: renderManufacturer(
                param<ManufacturerErrorParamDto>(1),
            ),
        }),
    },
];
