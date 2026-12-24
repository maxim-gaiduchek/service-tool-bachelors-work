import { useEffect } from 'react';

import { Button, Col, Row, Space } from 'antd';
import { useTranslation } from 'react-i18next';

import { CollapsableContainer } from 'components/containers';
import { Form, FormItemsProps } from 'components/forms';

import { FilteringConfig } from 'features/search';

export interface EntityFilterParamsMapper<TSearchParams, TFormParams> {
    toFormParams: (params: TSearchParams) => TFormParams;
    toSearchParams: (params: TFormParams) => TSearchParams;
}

export interface EntityFilterProps<TSearchParams, TFormParams = TSearchParams> {
    ns: string;
    filteringConfig?: FilteringConfig<TSearchParams>;
    formItemsProps: Omit<FormItemsProps, 'ns'> | undefined;
    paramsMapper?: EntityFilterParamsMapper<TSearchParams, TFormParams>;
}

export const EntityFilter = <TSearchParams, TFormParams = TSearchParams>({
    ns,
    filteringConfig,
    formItemsProps,
    paramsMapper,
}: EntityFilterProps<TSearchParams, TFormParams>) => {
    const [form] = Form.useForm<TFormParams>();
    const { t } = useTranslation();

    const fromParams = (searchParams: TSearchParams) => {
        if (paramsMapper?.toFormParams) {
            return paramsMapper.toFormParams(searchParams);
        }
        return searchParams as unknown as TFormParams;
    };

    const toParams = (formParams: TFormParams) => {
        if (paramsMapper?.toSearchParams) {
            return paramsMapper.toSearchParams(formParams);
        }
        return formParams as unknown as TSearchParams;
    };

    const reset = () => {
        form.resetFields();
        filteringConfig?.setFilterParams({} as TSearchParams);
    };

    const onFinish = (newParams: TFormParams) => {
        filteringConfig?.setFilterParams(toParams(newParams));
    };

    useEffect(() => {
        if (!filteringConfig?.filterParams) {
            form.resetFields();
            return;
        }
        form.setFieldsValue(fromParams(filteringConfig.filterParams));
    }, [filteringConfig?.filterParams, form]);

    return (
        <CollapsableContainer
            title={t(`${ns}.title`)}
            defaultOpen={false}
            forceRender
        >
            <Form
                form={form}
                layout="vertical"
                onFinish={onFinish}
                formItemsProps={{ ...formItemsProps, ns }}
            >
                <Row>
                    <Col>
                        <Space size="small">
                            <Button htmlType="submit" type="primary">
                                {t(`${ns}.actions.search`)}
                            </Button>
                            <Button onClick={reset}>
                                {t(`${ns}.actions.reset`)}
                            </Button>
                        </Space>
                    </Col>
                </Row>
            </Form>
        </CollapsableContainer>
    );
};
