import React from 'react';
import { Card, Row, Col, Statistic } from 'antd';
import { CalendarOutlined, UserOutlined, ClockCircleOutlined } from '@ant-design/icons';

const DoctorDashboard = () => {
  return (
    <div>
      <h1>Doctor Dashboard</h1>
      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={8}>
          <Card>
            <Statistic
              title="Today's Appointments"
              value={0}
              prefix={<CalendarOutlined />}
            />
          </Card>
        </Col>
        <Col span={8}>
          <Card>
            <Statistic
              title="Total Patients"
              value={0}
              prefix={<UserOutlined />}
            />
          </Card>
        </Col>
        <Col span={8}>
          <Card>
            <Statistic
              title="Available Slots"
              value={0}
              prefix={<ClockCircleOutlined />}
            />
          </Card>
        </Col>
      </Row>
      <Card title="Upcoming Appointments">
        <p>No appointments scheduled</p>
      </Card>
    </div>
  );
};

export default DoctorDashboard;

