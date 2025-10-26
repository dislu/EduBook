import React from 'react';
import styled from 'styled-components';

const TestSeriesContainer = styled.div`
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
`;

const Title = styled.h1`
  color: #2c3e50;
  text-align: center;
  margin-bottom: 2rem;
`;

const TestCard = styled.div`
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  padding: 1.5rem;
  margin-bottom: 1rem;
`;

const TestSeries = () => {
  return (
    <TestSeriesContainer>
      <Title>Test Series</Title>
      <TestCard>
        <h3>Test Series 1</h3>
        <p>Coming soon...</p>
      </TestCard>
      <TestCard>
        <h3>Test Series 2</h3>
        <p>Coming soon...</p>
      </TestCard>
    </TestSeriesContainer>
  );
};

export default TestSeries;