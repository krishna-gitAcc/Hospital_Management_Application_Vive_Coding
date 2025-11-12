import React from 'react';
import { Table, Tag, Button } from 'antd';
import { CalendarOutlined } from '@ant-design/icons';

const AppointmentList = () => {
  const columns = [
    {
      title: 'Date',
      dataIndex: 'appointmentDate',
      key: 'appointmentDate',
    },
    {
      title: 'Doctor',
      dataIndex: 'doctorName',
      key: 'doctorName',
    },
    {
      title: 'Status',
      dataIndex: 'status',
      key: 'status',
      render: (status) => <Tag color={status === 'CONFIRMED' ? 'green' : 'orange'}>{status}</Tag>,
    },
    {
      title: 'Actions',
      key: 'actions',
      render: () => <Button size="small">View Details</Button>,
    },
  ];

  const data = []; // Will be populated from API

  return (
    <div>
      <Table
        columns={columns}
        dataSource={data}
        rowKey="id"
        pagination={{ pageSize: 10 }}
        locale={{ emptyText: 'No appointments found' }}
      />
    </div>
  );
};

export default AppointmentList;

