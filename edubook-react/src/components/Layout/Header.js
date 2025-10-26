import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import styled from 'styled-components';
import { Menu, X, ChevronDown, User, LogOut } from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';
import { useAuth } from '../../hooks/useAuth';
import logo from '../../assets/logo.svg';

const HeaderContainer = styled.header`
  background: ${({ theme }) => theme.colors.background.primary};
  box-shadow: ${({ theme }) => theme.shadows.base};
  position: sticky;
  top: 0;
  z-index: 1000;
`;

const Nav = styled.nav`
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 ${({ theme }) => theme.spacing.md};
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 70px;
`;

const Logo = styled(Link)`
  display: flex;
  align-items: center;
  
  img {
    height: 40px;
    width: auto;
    transition: transform ${({ theme }) => theme.transitions.fast};
    
    &:hover {
      transform: scale(1.05);
    }
  }
`;

const NavMenu = styled.ul`
  display: flex;
  list-style: none;
  gap: ${({ theme }) => theme.spacing.xl};
  align-items: center;

  @media (max-width: ${({ theme }) => theme.breakpoints.md}) {
    position: fixed;
    top: 70px;
    left: 0;
    width: 100%;
    height: calc(100vh - 70px);
    background: ${({ theme }) => theme.colors.background.primary};
    flex-direction: column;
    justify-content: flex-start;
    padding: ${({ theme }) => theme.spacing.xl} 0;
    transform: translateX(${({ isOpen }) => (isOpen ? '0' : '-100%')});
    transition: transform ${({ theme }) => theme.transitions.base};
    box-shadow: ${({ theme }) => theme.shadows.lg};
  }
`;

const NavItem = styled.li`
  position: relative;
`;

const NavLink = styled(Link)`
  display: flex;
  align-items: center;
  gap: ${({ theme }) => theme.spacing.sm};
  color: ${({ theme }) => theme.colors.text.primary};
  font-weight: ${({ theme }) => theme.fonts.weights.medium};
  padding: ${({ theme }) => theme.spacing.sm} 0;
  transition: color ${({ theme }) => theme.transitions.fast};

  &:hover {
    color: ${({ theme }) => theme.colors.primary};
  }
`;

const DropdownMenu = styled(motion.div)`
  position: absolute;
  top: 100%;
  left: 0;
  background: ${({ theme }) => theme.colors.background.primary};
  min-width: 200px;
  box-shadow: ${({ theme }) => theme.shadows.lg};
  border-radius: ${({ theme }) => theme.borderRadius.md};
  padding: ${({ theme }) => theme.spacing.md} 0;
  z-index: 10;
`;

const DropdownLink = styled(Link)`
  display: block;
  padding: ${({ theme }) => theme.spacing.sm} ${({ theme }) => theme.spacing.md};
  color: ${({ theme }) => theme.colors.text.primary};
  transition: background-color ${({ theme }) => theme.transitions.fast};

  &:hover {
    background-color: ${({ theme }) => theme.colors.background.secondary};
    color: ${({ theme }) => theme.colors.primary};
  }
`;

const FreeBadge = styled.span`
  background: ${({ theme }) => theme.colors.success};
  color: white;
  font-size: ${({ theme }) => theme.fonts.sizes.xs};
  padding: 0.2rem 0.5rem;
  border-radius: ${({ theme }) => theme.borderRadius.full};
  font-weight: ${({ theme }) => theme.fonts.weights.semibold};
`;

const AuthButtons = styled.div`
  display: flex;
  gap: ${({ theme }) => theme.spacing.md};
  align-items: center;
`;

const Button = styled.button`
  padding: ${({ theme }) => theme.spacing.sm} ${({ theme }) => theme.spacing.md};
  border-radius: ${({ theme }) => theme.borderRadius.md};
  font-weight: ${({ theme }) => theme.fonts.weights.medium};
  transition: all ${({ theme }) => theme.transitions.fast};
  
  &.btn-outline {
    background: transparent;
    border: 2px solid ${({ theme }) => theme.colors.primary};
    color: ${({ theme }) => theme.colors.primary};
    
    &:hover {
      background: ${({ theme }) => theme.colors.primary};
      color: white;
    }
  }
  
  &.btn-primary {
    background: ${({ theme }) => theme.colors.primary};
    color: white;
    border: 2px solid ${({ theme }) => theme.colors.primary};
    
    &:hover {
      background: ${({ theme }) => theme.colors.primaryDark};
      border-color: ${({ theme }) => theme.colors.primaryDark};
    }
  }
`;

const MobileMenuToggle = styled.button`
  display: none;
  background: transparent;
  color: ${({ theme }) => theme.colors.text.primary};
  font-size: ${({ theme }) => theme.fonts.sizes.lg};

  @media (max-width: ${({ theme }) => theme.breakpoints.md}) {
    display: block;
  }
`;

const UserMenu = styled.div`
  position: relative;
`;

const UserButton = styled.button`
  display: flex;
  align-items: center;
  gap: ${({ theme }) => theme.spacing.sm};
  background: transparent;
  color: ${({ theme }) => theme.colors.text.primary};
  font-weight: ${({ theme }) => theme.fonts.weights.medium};
`;

const Header = () => {
  const [isMenuOpen, setIsMenuOpen] = useState(false);
  const [activeDropdown, setActiveDropdown] = useState(null);
  const [userMenuOpen, setUserMenuOpen] = useState(false);
  const { user, logout, isAuthenticated } = useAuth();
  const navigate = useNavigate();

  const examCategories = [
    { name: 'SSC Exams', path: '/test-series?category=ssc' },
    { name: 'Banking Exams', path: '/test-series?category=banking' },
    { name: 'Railways Exams', path: '/test-series?category=railways' },
    { name: 'Teaching Exams', path: '/test-series?category=teaching' },
    { name: 'Defence Exams', path: '/test-series?category=defence' },
    { name: 'UPSC/Civil Services', path: '/test-series?category=upsc' },
  ];

  const moreLinks = [
    { name: 'Why EduBook', path: '/#why-edubook' },
    { name: 'Success Stories', path: '/#success-stories' },
    { name: 'Contact Us', path: '/#contact' },
  ];

  const toggleMobileMenu = () => {
    setIsMenuOpen(!isMenuOpen);
  };

  const handleDropdown = (dropdown) => {
    setActiveDropdown(activeDropdown === dropdown ? null : dropdown);
  };

  const handleLogout = () => {
    logout();
    setUserMenuOpen(false);
    navigate('/');
  };

  return (
    <HeaderContainer>
      <Nav>
        <Logo to="/">
          <img src={logo} alt="EduBook - Your Gateway to Success" />
        </Logo>

        <NavMenu isOpen={isMenuOpen}>
          <NavItem>
            <NavLink
              to="#"
              onClick={(e) => {
                e.preventDefault();
                handleDropdown('exams');
              }}
            >
              Exams <ChevronDown size={16} />
            </NavLink>
            <AnimatePresence>
              {activeDropdown === 'exams' && (
                <DropdownMenu
                  initial={{ opacity: 0, y: -10 }}
                  animate={{ opacity: 1, y: 0 }}
                  exit={{ opacity: 0, y: -10 }}
                  transition={{ duration: 0.2 }}
                >
                  {examCategories.map((category) => (
                    <DropdownLink
                      key={category.name}
                      to={category.path}
                      onClick={() => setActiveDropdown(null)}
                    >
                      {category.name}
                    </DropdownLink>
                  ))}
                </DropdownMenu>
              )}
            </AnimatePresence>
          </NavItem>

          <NavItem>
            <NavLink to="/courses">SuperCoaching</NavLink>
          </NavItem>

          <NavItem>
            <NavLink to="/#live-classes">
              Live Classes <FreeBadge>FREE</FreeBadge>
            </NavLink>
          </NavItem>

          <NavItem>
            <NavLink to="/test-series">Test Series</NavLink>
          </NavItem>

          <NavItem>
            <NavLink to="/test-series#pass-promotion">Pass</NavLink>
          </NavItem>

          <NavItem>
            <NavLink
              to="#"
              onClick={(e) => {
                e.preventDefault();
                handleDropdown('more');
              }}
            >
              More <ChevronDown size={16} />
            </NavLink>
            <AnimatePresence>
              {activeDropdown === 'more' && (
                <DropdownMenu
                  initial={{ opacity: 0, y: -10 }}
                  animate={{ opacity: 1, y: 0 }}
                  exit={{ opacity: 0, y: -10 }}
                  transition={{ duration: 0.2 }}
                >
                  {moreLinks.map((link) => (
                    <DropdownLink
                      key={link.name}
                      to={link.path}
                      onClick={() => setActiveDropdown(null)}
                    >
                      {link.name}
                    </DropdownLink>
                  ))}
                </DropdownMenu>
              )}
            </AnimatePresence>
          </NavItem>
        </NavMenu>

        <AuthButtons>
          {isAuthenticated ? (
            <UserMenu>
              <UserButton
                onClick={() => setUserMenuOpen(!userMenuOpen)}
              >
                <User size={20} />
                {user?.name}
                <ChevronDown size={16} />
              </UserButton>
              <AnimatePresence>
                {userMenuOpen && (
                  <DropdownMenu
                    initial={{ opacity: 0, y: -10 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -10 }}
                    transition={{ duration: 0.2 }}
                  >
                    <DropdownLink to="/profile">
                      Profile
                    </DropdownLink>
                    <DropdownLink to="/my-courses">
                      My Courses
                    </DropdownLink>
                    <DropdownLink
                      to="#"
                      onClick={(e) => {
                        e.preventDefault();
                        handleLogout();
                      }}
                    >
                      <LogOut size={16} style={{ marginRight: '8px' }} />
                      Logout
                    </DropdownLink>
                  </DropdownMenu>
                )}
              </AnimatePresence>
            </UserMenu>
          ) : (
            <>
              <Button
                className="btn-outline"
                onClick={() => navigate('/login')}
              >
                Log in
              </Button>
              <Button
                className="btn-primary"
                onClick={() => navigate('/register')}
              >
                Get Started
              </Button>
            </>
          )}

          <MobileMenuToggle onClick={toggleMobileMenu}>
            {isMenuOpen ? <X size={24} /> : <Menu size={24} />}
          </MobileMenuToggle>
        </AuthButtons>
      </Nav>
    </HeaderContainer>
  );
};

export default Header;