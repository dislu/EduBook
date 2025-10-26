import React from 'react';
import styled from 'styled-components';
import { Link } from 'react-router-dom';
import { Mail, Phone, MapPin, Facebook, Twitter, Instagram, Youtube } from 'lucide-react';
import logo from '../../assets/logo.svg';

const FooterContainer = styled.footer`
  background: ${({ theme }) => theme.colors.background.dark};
  color: ${({ theme }) => theme.colors.text.white};
  padding: ${({ theme }) => theme.spacing['3xl']} 0 ${({ theme }) => theme.spacing.lg};
`;

const FooterContent = styled.div`
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 ${({ theme }) => theme.spacing.md};
`;

const FooterGrid = styled.div`
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: ${({ theme }) => theme.spacing['2xl']};
  margin-bottom: ${({ theme }) => theme.spacing['2xl']};

  @media (max-width: ${({ theme }) => theme.breakpoints.lg}) {
    grid-template-columns: 1fr 1fr;
    gap: ${({ theme }) => theme.spacing.xl};
  }

  @media (max-width: ${({ theme }) => theme.breakpoints.md}) {
    grid-template-columns: 1fr;
    gap: ${({ theme }) => theme.spacing.lg};
  }
`;

const FooterSection = styled.div`
  h3 {
    font-size: ${({ theme }) => theme.fonts.sizes.xl};
    font-weight: ${({ theme }) => theme.fonts.weights.semibold};
    margin-bottom: ${({ theme }) => theme.spacing.md};
    color: ${({ theme }) => theme.colors.text.white};
  }

  p {
    color: ${({ theme }) => theme.colors.text.light};
    line-height: 1.6;
    margin-bottom: ${({ theme }) => theme.spacing.sm};
  }
`;

const FooterLogo = styled.div`
  display: flex;
  align-items: center;
  margin-bottom: ${({ theme }) => theme.spacing.md};

  img {
    height: 40px;
    width: auto;
    filter: brightness(0) invert(1);
  }
`;

const FooterLinks = styled.ul`
  list-style: none;
  padding: 0;
  margin: 0;

  li {
    margin-bottom: ${({ theme }) => theme.spacing.sm};
  }

  a {
    color: ${({ theme }) => theme.colors.text.light};
    text-decoration: none;
    transition: color ${({ theme }) => theme.transitions.fast};

    &:hover {
      color: ${({ theme }) => theme.colors.accent};
    }
  }
`;

const ContactInfo = styled.div`
  display: flex;
  align-items: center;
  gap: ${({ theme }) => theme.spacing.sm};
  margin-bottom: ${({ theme }) => theme.spacing.sm};
  color: ${({ theme }) => theme.colors.text.light};

  svg {
    color: ${({ theme }) => theme.colors.accent};
  }
`;

const SocialLinks = styled.div`
  display: flex;
  gap: ${({ theme }) => theme.spacing.md};
  margin-top: ${({ theme }) => theme.spacing.md};
`;

const SocialLink = styled.a`
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: ${({ theme }) => theme.colors.primary};
  border-radius: 50%;
  color: white;
  transition: all ${({ theme }) => theme.transitions.fast};

  &:hover {
    background: ${({ theme }) => theme.colors.accent};
    transform: translateY(-2px);
  }
`;

const FooterBottom = styled.div`
  border-top: 1px solid ${({ theme }) => theme.colors.border.dark};
  padding-top: ${({ theme }) => theme.spacing.lg};
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: ${({ theme }) => theme.spacing.md};

  @media (max-width: ${({ theme }) => theme.breakpoints.md}) {
    flex-direction: column;
    text-align: center;
  }
`;

const Copyright = styled.p`
  color: ${({ theme }) => theme.colors.text.light};
  margin: 0;
`;

const FooterBottomLinks = styled.div`
  display: flex;
  gap: ${({ theme }) => theme.spacing.lg};

  a {
    color: ${({ theme }) => theme.colors.text.light};
    text-decoration: none;
    transition: color ${({ theme }) => theme.transitions.fast};

    &:hover {
      color: ${({ theme }) => theme.colors.accent};
    }
  }

  @media (max-width: ${({ theme }) => theme.breakpoints.md}) {
    flex-wrap: wrap;
    justify-content: center;
  }
`;

const Footer = () => {
  return (
    <FooterContainer>
      <FooterContent>
        <FooterGrid>
          <FooterSection>
            <FooterLogo>
              <img src={logo} alt="EduBook" />
            </FooterLogo>
            <p>
              EduBook is your trusted partner for competitive exam preparation. 
              We provide comprehensive courses, test series, and expert guidance 
              to help you achieve your dream career.
            </p>
            <ContactInfo>
              <Mail size={18} />
              <span>support@edubook.com</span>
            </ContactInfo>
            <ContactInfo>
              <Phone size={18} />
              <span>+91 98765 43210</span>
            </ContactInfo>
            <ContactInfo>
              <MapPin size={18} />
              <span>New Delhi, India</span>
            </ContactInfo>
            <SocialLinks>
              <SocialLink href="#" aria-label="Facebook">
                <Facebook size={20} />
              </SocialLink>
              <SocialLink href="#" aria-label="Twitter">
                <Twitter size={20} />
              </SocialLink>
              <SocialLink href="#" aria-label="Instagram">
                <Instagram size={20} />
              </SocialLink>
              <SocialLink href="#" aria-label="Youtube">
                <Youtube size={20} />
              </SocialLink>
            </SocialLinks>
          </FooterSection>

          <FooterSection>
            <h3>Courses</h3>
            <FooterLinks>
              <li><Link to="/courses?category=ssc">SSC Preparation</Link></li>
              <li><Link to="/courses?category=banking">Banking Exams</Link></li>
              <li><Link to="/courses?category=railways">Railways Exams</Link></li>
              <li><Link to="/courses?category=teaching">Teaching Exams</Link></li>
              <li><Link to="/courses?category=defence">Defence Exams</Link></li>
              <li><Link to="/courses?category=upsc">UPSC Preparation</Link></li>
            </FooterLinks>
          </FooterSection>

          <FooterSection>
            <h3>Test Series</h3>
            <FooterLinks>
              <li><Link to="/test-series?category=ssc">SSC Mock Tests</Link></li>
              <li><Link to="/test-series?category=banking">Banking Mock Tests</Link></li>
              <li><Link to="/test-series?category=railways">Railways Mock Tests</Link></li>
              <li><Link to="/test-series?category=teaching">Teaching Mock Tests</Link></li>
              <li><Link to="/test-series?category=defence">Defence Mock Tests</Link></li>
              <li><Link to="/test-series?category=upsc">UPSC Mock Tests</Link></li>
            </FooterLinks>
          </FooterSection>

          <FooterSection>
            <h3>Company</h3>
            <FooterLinks>
              <li><Link to="/about">About Us</Link></li>
              <li><Link to="/careers">Careers</Link></li>
              <li><Link to="/blog">Blog</Link></li>
              <li><Link to="/contact">Contact Us</Link></li>
              <li><Link to="/help">Help Center</Link></li>
              <li><Link to="/testimonials">Success Stories</Link></li>
            </FooterLinks>
          </FooterSection>
        </FooterGrid>

        <FooterBottom>
          <Copyright>
            © 2025 EduBook. All rights reserved. | Empowering dreams through education.
          </Copyright>
          <FooterBottomLinks>
            <Link to="/privacy">Privacy Policy</Link>
            <Link to="/terms">Terms of Service</Link>
            <Link to="/refund">Refund Policy</Link>
          </FooterBottomLinks>
        </FooterBottom>
      </FooterContent>
    </FooterContainer>
  );
};

export default Footer;