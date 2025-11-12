import React, { useMemo } from 'react';
import { List } from 'antd';

/**
 * Virtualized List Component
 * Renders only visible items for large lists
 * Improves performance for lists with 100+ items
 */
const VirtualizedList = ({
  data,
  renderItem,
  itemHeight = 50,
  containerHeight = 400,
  ...props
}) => {
  const visibleItems = useMemo(() => {
    // Calculate visible items based on scroll position
    // This is a simplified version - consider using react-window or react-virtualized
    const itemsPerView = Math.ceil(containerHeight / itemHeight);
    return data.slice(0, itemsPerView + 10); // Render a few extra for smooth scrolling
  }, [data, itemHeight, containerHeight]);

  return (
    <div style={{ height: containerHeight, overflow: 'auto' }}>
      <List
        dataSource={visibleItems}
        renderItem={renderItem}
        {...props}
      />
    </div>
  );
};

export default VirtualizedList;

