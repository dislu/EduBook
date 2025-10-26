import React, { useState, useEffect } from 'react';
import styled from 'styled-components';
import { motion } from 'framer-motion';
import { useQuery } from 'react-query';
import { Link } from 'react-router-dom';
import { Play, Users, BookOpen, Award, Star, ArrowRight, CheckCircle } from 'lucide-react';
import { statsAPI } from '../services/api';

const HomeContainer = styled.div`
  min-height: 100vh;
`;

const HeroSection = styled.section`
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: ${({ theme }) => theme.spacing['4xl']} 0;
  text-align: center;
`;

const HeroContent = styled.div`
  max-width: 800px;
  margin: 0 auto;
  padding: 0 ${({ theme }) => theme.spacing.md};
`;

const HeroTitle = styled(motion.h1)`
  font-size: ${({ theme }) => theme.fonts.sizes['4xl']};
  font-weight: ${({ theme }) => theme.fonts.weights.bold};
  margin-bottom: ${({ theme }) => theme.spacing.lg};
  line-height: 1.2;

  @media (max-width: ${({ theme }) => theme.breakpoints.md}) {
    font-size: ${({ theme }) => theme.fonts.sizes['3xl']};
  }
`;

const HeroSubtitle = styled(motion.p)`
  font-size: ${({ theme }) => theme.fonts.sizes.xl};
  margin-bottom: ${({ theme }) => theme.spacing['2xl']};
  opacity: 0.9;
`;

const HeroButtons = styled(motion.div)`
  display: flex;
  gap: ${({ theme }) => theme.spacing.md};
  justify-content: center;
  flex-wrap: wrap;
`;

const Button = styled(Link)`
  display: inline-flex;
  align-items: center;
  gap: ${({ theme }) => theme.spacing.sm};
  padding: ${({ theme }) => theme.spacing.md} ${({ theme }) => theme.spacing.xl};
  border-radius: ${({ theme }) => theme.borderRadius.md};
  font-weight: ${({ theme }) => theme.fonts.weights.semibold};
  text-decoration: none;
  transition: all ${({ theme }) => theme.transitions.fast};
  
  &.btn-primary {
    background: ${({ theme }) => theme.colors.accent};
    color: ${({ theme }) => theme.colors.text.primary};
    
    &:hover {
      background: #f59e0b;
      transform: translateY(-2px);
    }
  }
  
  &.btn-secondary {
    background: transparent;
    color: white;
    border: 2px solid white;
    
    &:hover {
      background: white;
      color: ${({ theme }) => theme.colors.text.primary};
    }
  }
`;

const StatsSection = styled.section`
  background: ${({ theme }) => theme.colors.background.secondary};
  padding: ${({ theme }) => theme.spacing['3xl']} 0;
`;

const StatsGrid = styled.div`
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: ${({ theme }) => theme.spacing.xl};
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 ${({ theme }) => theme.spacing.md};
`;

const StatCard = styled(motion.div)`
  text-align: center;
  padding: ${({ theme }) => theme.spacing.xl};
  background: white;
  border-radius: ${({ theme }) => theme.borderRadius.lg};
  box-shadow: ${({ theme }) => theme.shadows.md};
`;

const StatNumber = styled.div`
  font-size: ${({ theme }) => theme.fonts.sizes['3xl']};
  font-weight: ${({ theme }) => theme.fonts.weights.bold};
  color: ${({ theme }) => theme.colors.primary};
  margin-bottom: ${({ theme }) => theme.spacing.sm};
`;

const StatLabel = styled.div`
  font-size: ${({ theme }) => theme.fonts.sizes.lg};
  color: ${({ theme }) => theme.colors.text.secondary};
`;

const Section = styled.section`
  padding: ${({ theme }) => theme.spacing['3xl']} 0;
`;

const SectionTitle = styled.h2`
  font-size: ${({ theme }) => theme.fonts.sizes['3xl']};
  font-weight: ${({ theme }) => theme.fonts.weights.bold};
  text-align: center;
  margin-bottom: ${({ theme }) => theme.spacing['2xl']};
  color: ${({ theme }) => theme.colors.text.primary};
`;

const ExamGrid = styled.div`
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: ${({ theme }) => theme.spacing.xl};
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 ${({ theme }) => theme.spacing.md};
`;

const ExamCard = styled(motion.div)`
  background: white;
  border-radius: ${({ theme }) => theme.borderRadius.lg};
  box-shadow: ${({ theme }) => theme.shadows.base};
  padding: ${({ theme }) => theme.spacing.xl};
  text-align: center;
  transition: all ${({ theme }) => theme.transitions.base};
  cursor: pointer;
  
  &:hover {
    box-shadow: ${({ theme }) => theme.shadows.lg};
    transform: translateY(-4px);
  }
`;

const ExamIcon = styled.img`
  width: 80px;
  height: 80px;
  margin: 0 auto ${({ theme }) => theme.spacing.md};
  border-radius: ${({ theme }) => theme.borderRadius.md};
`;

const ExamTitle = styled.h3`
  font-size: ${({ theme }) => theme.fonts.sizes.xl};
  font-weight: ${({ theme }) => theme.fonts.weights.semibold};
  margin-bottom: ${({ theme }) => theme.spacing.sm};
  color: ${({ theme }) => theme.colors.text.primary};
`;

const ExamDescription = styled.p`
  color: ${({ theme }) => theme.colors.text.secondary};
  margin-bottom: ${({ theme }) => theme.spacing.md};
`;

const ViewDetailsButton = styled.button`
  background: ${({ theme }) => theme.colors.primary};
  color: white;
  border: none;
  padding: ${({ theme }) => theme.spacing.sm} ${({ theme }) => theme.spacing.md};
  border-radius: ${({ theme }) => theme.borderRadius.md};
  font-weight: ${({ theme }) => theme.fonts.weights.medium};
  cursor: pointer;
  transition: background ${({ theme }) => theme.transitions.fast};
  
  &:hover {
    background: ${({ theme }) => theme.colors.primaryDark};
  }
`;

const FeaturesSection = styled.section`
  background: ${({ theme }) => theme.colors.background.secondary};
  padding: ${({ theme }) => theme.spacing['3xl']} 0;
`;

const FeaturesGrid = styled.div`
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: ${({ theme }) => theme.spacing.xl};
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 ${({ theme }) => theme.spacing.md};
`;

const FeatureCard = styled(motion.div)`
  background: white;
  padding: ${({ theme }) => theme.spacing.xl};
  border-radius: ${({ theme }) => theme.borderRadius.lg};
  box-shadow: ${({ theme }) => theme.shadows.base};
  text-align: center;
`;

const FeatureIcon = styled.div`
  width: 80px;
  height: 80px;
  background: ${({ theme }) => theme.colors.primary};
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto ${({ theme }) => theme.spacing.md};
  color: white;
`;

const FeatureTitle = styled.h3`
  font-size: ${({ theme }) => theme.fonts.sizes.xl};
  font-weight: ${({ theme }) => theme.fonts.weights.semibold};
  margin-bottom: ${({ theme }) => theme.spacing.sm};
`;

const FeatureDescription = styled.p`
  color: ${({ theme }) => theme.colors.text.secondary};
`;

const Home = () => {
  const [selectedCategory, setSelectedCategory] = useState('SSC Exams');
  
  const { data: stats } = useQuery('stats', statsAPI.getStats, {
    staleTime: 300000,
  });

  const examData = {
    'SSC Exams': [
      { 
        img: 'https://via.placeholder.com/80x80/EF4444/FFFFFF?text=SSC', 
        title: 'SSC CGL', 
        desc: 'Staff Selection Commission Combined Graduate Level' 
      },
      { 
        img: 'https://via.placeholder.com/80x80/EF4444/FFFFFF?text=CHSL', 
        title: 'SSC CHSL', 
        desc: 'Combined Higher Secondary Level' 
      },
      { 
        img: 'https://via.placeholder.com/80x80/EF4444/FFFFFF?text=JE', 
        title: 'SSC JE', 
        desc: 'Junior Engineer Examination' 
      },
      { 
        img: 'https://via.placeholder.com/80x80/EF4444/FFFFFF?text=MTS', 
        title: 'SSC MTS', 
        desc: 'Multi Tasking Staff' 
      }
    ],
    'Banking Exams': [
      { 
        img: 'https://via.placeholder.com/80x80/10B981/FFFFFF?text=IBPS', 
        title: 'IBPS PO', 
        desc: 'Institute of Banking Personnel Selection' 
      },
      { 
        img: 'https://via.placeholder.com/80x80/10B981/FFFFFF?text=SBI', 
        title: 'SBI PO', 
        desc: 'State Bank of India Probationary Officer' 
      },
      { 
        img: 'https://via.placeholder.com/80x80/10B981/FFFFFF?text=RBI', 
        title: 'RBI Grade B', 
        desc: 'Reserve Bank of India Grade B Officer' 
      },
      { 
        img: 'https://via.placeholder.com/80x80/10B981/FFFFFF?text=NABARD', 
        title: 'NABARD Grade A', 
        desc: 'National Bank for Agriculture and Rural Development' 
      }
    ]
  };

  const features = [
    {
      icon: <BookOpen size={40} />,
      title: 'Expert Faculty',
      description: 'Learn from industry experts and experienced teachers with proven track records.'
    },
    {
      icon: <Users size={40} />,
      title: 'Live Classes',
      description: 'Interactive live sessions with doubt clearing and personalized attention.'
    },
    {
      icon: <Award size={40} />,
      title: 'Test Series',
      description: 'Comprehensive test series with detailed analysis and performance tracking.'
    },
    {
      icon: <CheckCircle size={40} />,
      title: 'Success Guarantee',
      description: 'Our proven methodology has helped thousands achieve their dream jobs.'
    }
  ];

  return (
    <HomeContainer>
      <HeroSection>
        <HeroContent>
          <HeroTitle
            initial={{ opacity: 0, y: 50 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.6 }}
          >
            One Destination for Complete Exam Preparation
          </HeroTitle>
          <HeroSubtitle
            initial={{ opacity: 0, y: 30 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.6, delay: 0.2 }}
          >
            Master any competitive exam with our comprehensive courses, test series, and expert guidance
          </HeroSubtitle>
          <HeroButtons
            initial={{ opacity: 0, y: 30 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.6, delay: 0.4 }}
          >
            <Button to="/courses" className="btn-primary">
              <Play size={20} />
              Start Learning
            </Button>
            <Button to="/test-series" className="btn-secondary">
              <BookOpen size={20} />
              Practice Tests
            </Button>
          </HeroButtons>
        </HeroContent>
      </HeroSection>

      <StatsSection>
        <StatsGrid>
          <StatCard
            initial={{ opacity: 0, y: 30 }}
            whileInView={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5 }}
            viewport={{ once: true }}
          >
            <StatNumber>{stats?.totalStudents || '10,00,000'}+</StatNumber>
            <StatLabel>Students Enrolled</StatLabel>
          </StatCard>
          <StatCard
            initial={{ opacity: 0, y: 30 }}
            whileInView={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5, delay: 0.1 }}
            viewport={{ once: true }}
          >
            <StatNumber>{stats?.totalCourses || '500'}+</StatNumber>
            <StatLabel>Expert Courses</StatLabel>
          </StatCard>
          <StatCard
            initial={{ opacity: 0, y: 30 }}
            whileInView={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5, delay: 0.2 }}
            viewport={{ once: true }}
          >
            <StatNumber>{stats?.successRate || '95'}%</StatNumber>
            <StatLabel>Success Rate</StatLabel>
          </StatCard>
          <StatCard
            initial={{ opacity: 0, y: 30 }}
            whileInView={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5, delay: 0.3 }}
            viewport={{ once: true }}
          >
            <StatNumber>{stats?.totalTests || '10,000'}+</StatNumber>
            <StatLabel>Practice Tests</StatLabel>
          </StatCard>
        </StatsGrid>
      </StatsSection>

      <Section id="popular-exams">
        <div className="container">
          <SectionTitle>Popular Exam Categories</SectionTitle>
          <ExamGrid>
            {examData[selectedCategory]?.map((exam, index) => (
              <ExamCard
                key={exam.title}
                initial={{ opacity: 0, y: 30 }}
                whileInView={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.5, delay: index * 0.1 }}
                viewport={{ once: true }}
              >
                <ExamIcon src={exam.img} alt={exam.title} />
                <ExamTitle>{exam.title}</ExamTitle>
                <ExamDescription>{exam.desc}</ExamDescription>
                <ViewDetailsButton>
                  View Details
                  <ArrowRight size={16} style={{ marginLeft: '8px' }} />
                </ViewDetailsButton>
              </ExamCard>
            ))}
          </ExamGrid>
        </div>
      </Section>

      <FeaturesSection>
        <div className="container">
          <SectionTitle>Why Choose EduBook?</SectionTitle>
          <FeaturesGrid>
            {features.map((feature, index) => (
              <FeatureCard
                key={feature.title}
                initial={{ opacity: 0, y: 30 }}
                whileInView={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.5, delay: index * 0.1 }}
                viewport={{ once: true }}
              >
                <FeatureIcon>{feature.icon}</FeatureIcon>
                <FeatureTitle>{feature.title}</FeatureTitle>
                <FeatureDescription>{feature.description}</FeatureDescription>
              </FeatureCard>
            ))}
          </FeaturesGrid>
        </div>
      </FeaturesSection>
    </HomeContainer>
  );
};

export default Home;