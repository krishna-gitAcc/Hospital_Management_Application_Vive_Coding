import React, { memo } from 'react';
import { Table } from 'antd';

/**
 * Memoized Table Component
 * Prevents re-renders when parent re-renders but props haven't changed
 */
const MemoizedTable = memo(({ columns, dataSource, loading, ...props }) => {
  return (
    <Table
      columns={columns}
      dataSource={dataSource}
      loading={loading}
      rowKey="id"
      pagination={{
        pageSize: 10,
        showSizeChanger: true,
        showTotal: (total) => `Total ${total} items`,
      }}
      {...props}
    />
  );
}, (prevProps, nextProps) => {
  // Custom comparison function
  return (
    prevProps.dataSource === nextProps.dataSource &&
    prevProps.loading === nextProps.loading &&
    prevProps.columns === nextProps.columns
  );
});

MemoizedTable.displayName = 'MemoizedTable';

export default MemoizedTable;

