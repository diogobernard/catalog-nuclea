export type UsageProduct = {
  name: string;
  label: string;
  active: boolean;
};

export type UsageIntegration = {
  id: string;
  product: string;
  origin_id: string;
  destination_id: string;
};

export type ComponentUsages = {
  component: string;
  products?: UsageProduct[];
  integrations?: UsageIntegration[];
};
