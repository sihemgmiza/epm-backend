import React, { useState, useEffect, useMemo, useCallback } from 'react';
import { LineChart, Line, AreaChart, Area, BarChart, Bar, PieChart, Pie, Cell, RadarChart, Radar, PolarGrid, PolarAngleAxis, PolarRadiusAxis, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import { Search, Menu, X, ChevronDown, ChevronRight, Plus, Edit2, Trash2, Eye, Download, Upload, Filter, RefreshCw, Bell, Settings, User, LogOut, Home, Users, Award, Target, TrendingUp, Calendar, FileText, Briefcase, Star, AlertTriangle, CheckCircle, Clock, ArrowUp, ArrowDown, BarChart2, Activity, Zap, Shield, MapPin, Link, Layers, Grid, List, Check, AlertCircle, PlayCircle, Flag, Heart, Save, DollarSign, GitBranch, GitMerge, Tag, Database, Server, Cloud, Code, Box } from 'lucide-react';

// ============================================================================
// EXCELLENCE PERFORMANCE MANAGEMENT - REACT APPLICATION v8.1
// Couvre les 18 Epics du projet EPM avec Architecture Simplifiée v8.1
// 230 User Stories | 1768 Story Points | PostgreSQL + Redis
// ============================================================================

const theme = {
  colors: {
    bgPrimary: '#0a0b14', bgSecondary: '#12141f', bgTertiary: '#1a1d2e', bgCard: '#151829', bgHover: '#1e2235',
    cyan: '#00e5ff', cyanLight: '#5ff4ff', cyanMuted: 'rgba(0,229,255,0.12)',
    magenta: '#ff00d4', magentaMuted: 'rgba(255,0,212,0.12)',
    lime: '#00ff7f', limeMuted: 'rgba(0,255,127,0.12)',
    orange: '#ff7043', orangeMuted: 'rgba(255,112,67,0.12)',
    purple: '#ab47bc', purpleMuted: 'rgba(171,71,188,0.12)',
    blue: '#42a5f5', yellow: '#ffca28',
    success: '#4caf50', warning: '#ff9800', danger: '#f44336', info: '#00bcd4',
    textPrimary: '#ffffff', textSecondary: '#a8afc7', textMuted: '#6b7394',
    borderDark: '#252940', borderLight: '#363c58'
  }
};

// Mock Data covering all 18 Epics
const DATA = {
  competencies: [
    { id: 'COMP001', code: 'JAVA', name: 'Java', category: 'Langages', domain: 'Backend', level: 4, isCritical: true, status: 'active' },
    { id: 'COMP002', code: 'SPRING', name: 'Spring Boot', category: 'Frameworks', domain: 'Backend', level: 4, isCritical: true, status: 'active' },
    { id: 'COMP003', code: 'REACT', name: 'React.js', category: 'Frameworks', domain: 'Frontend', level: 4, isCritical: true, status: 'active' },
    { id: 'COMP004', code: 'TS', name: 'TypeScript', category: 'Langages', domain: 'Frontend', level: 3, isCritical: false, status: 'active' },
    { id: 'COMP005', code: 'PYTHON', name: 'Python', category: 'Langages', domain: 'Data', level: 3, isCritical: true, status: 'active' },
    { id: 'COMP006', code: 'ML', name: 'Machine Learning', category: 'Data Science', domain: 'Data', level: 5, isCritical: true, status: 'active' },
    { id: 'COMP007', code: 'K8S', name: 'Kubernetes', category: 'DevOps', domain: 'Infrastructure', level: 5, isCritical: true, status: 'active' },
    { id: 'COMP008', code: 'DOCKER', name: 'Docker', category: 'DevOps', domain: 'Infrastructure', level: 3, isCritical: false, status: 'active' },
    { id: 'COMP009', code: 'AWS', name: 'AWS Cloud', category: 'Cloud', domain: 'Infrastructure', level: 4, isCritical: true, status: 'active' },
    { id: 'COMP010', code: 'PGSQL', name: 'PostgreSQL', category: 'Databases', domain: 'Backend', level: 3, isCritical: true, status: 'active' },
    { id: 'COMP011', code: 'REST', name: 'Architecture REST', category: 'Architecture', domain: 'Backend', level: 3, isCritical: false, status: 'active' },
    { id: 'COMP012', code: 'MICRO', name: 'Microservices', category: 'Architecture', domain: 'Backend', level: 5, isCritical: true, status: 'active' },
    { id: 'COMP013', code: 'ARCHI', name: 'Architecture Logicielle', category: 'Architecture', domain: 'Backend', level: 5, isCritical: true, status: 'active' },
    { id: 'COMP014', code: 'AGILE', name: 'Méthodologie Agile', category: 'Soft Skills', domain: 'Management', level: 3, isCritical: false, status: 'active' },
    { id: 'COMP015', code: 'LEAD', name: 'Leadership', category: 'Soft Skills', domain: 'Management', level: 4, isCritical: true, status: 'active' }
  ],
  categories: [
    { id: 'CAT001', name: 'Langages', count: 3, color: '#00e5ff' },
    { id: 'CAT002', name: 'Frameworks', count: 2, color: '#ff00d4' },
    { id: 'CAT003', name: 'Data Science', count: 1, color: '#00ff7f' },
    { id: 'CAT004', name: 'DevOps', count: 2, color: '#ff7043' },
    { id: 'CAT005', name: 'Cloud', count: 1, color: '#ab47bc' },
    { id: 'CAT006', name: 'Databases', count: 1, color: '#42a5f5' },
    { id: 'CAT007', name: 'Architecture', count: 3, color: '#ffca28' },
    { id: 'CAT008', name: 'Soft Skills', count: 2, color: '#4caf50' }
  ],
  departments: [
    { id: 'DEP001', name: 'Engineering', code: 'ENG', headCount: 45, color: '#00e5ff' },
    { id: 'DEP002', name: 'Data & Analytics', code: 'DATA', headCount: 18, color: '#ff00d4' },
    { id: 'DEP003', name: 'Product', code: 'PROD', headCount: 12, color: '#00ff7f' },
    { id: 'DEP004', name: 'DevOps & Infrastructure', code: 'DEVOPS', headCount: 10, color: '#ff7043' },
    { id: 'DEP005', name: 'Quality Assurance', code: 'QA', headCount: 8, color: '#ab47bc' }
  ],
  employees: [
    { id: 'EMP001', firstName: 'Jean', lastName: 'DUPONT', email: 'jean.dupont@company.com', deptId: 'DEP001', deptName: 'Engineering', jobTitle: 'Senior Developer', hireDate: '2020-03-15', ladderId: 'LAD01', stepIndex: 3,
      skills: [{ compId: 'COMP001', level: 4, validated: true }, { compId: 'COMP002', level: 4, validated: true }, { compId: 'COMP003', level: 3, validated: true }, { compId: 'COMP009', level: 3, validated: true }],
      keyPersonScore: 78, keyPersonLevel: 'CRITICAL', isMentor: true, isTrainer: true, performanceRating: 4, potentialRating: 4, nineBoxPosition: 'Star' },
    { id: 'EMP002', firstName: 'Marie', lastName: 'MARTIN', email: 'marie.martin@company.com', deptId: 'DEP001', deptName: 'Engineering', jobTitle: 'Tech Lead', hireDate: '2019-06-01', ladderId: 'LAD01', stepIndex: 4,
      skills: [{ compId: 'COMP003', level: 5, validated: true }, { compId: 'COMP004', level: 4, validated: true }, { compId: 'COMP001', level: 3, validated: true }, { compId: 'COMP015', level: 4, validated: true }],
      keyPersonScore: 82, keyPersonLevel: 'CRITICAL', isMentor: true, isTrainer: true, performanceRating: 5, potentialRating: 4, nineBoxPosition: 'Star' },
    { id: 'EMP003', firstName: 'Pierre', lastName: 'DURAND', email: 'pierre.durand@company.com', deptId: 'DEP004', deptName: 'DevOps', jobTitle: 'DevOps Engineer', hireDate: '2021-01-15', ladderId: 'LAD02', stepIndex: 2,
      skills: [{ compId: 'COMP007', level: 4, validated: true }, { compId: 'COMP008', level: 4, validated: true }, { compId: 'COMP009', level: 4, validated: true }],
      keyPersonScore: 65, keyPersonLevel: 'HIGH', isMentor: false, isTrainer: true, performanceRating: 4, potentialRating: 3, nineBoxPosition: 'Workhorse' },
    { id: 'EMP004', firstName: 'Sophie', lastName: 'BERNARD', email: 'sophie.bernard@company.com', deptId: 'DEP002', deptName: 'Data & Analytics', jobTitle: 'Data Scientist Lead', hireDate: '2018-09-01', ladderId: 'LAD03', stepIndex: 4,
      skills: [{ compId: 'COMP005', level: 5, validated: true }, { compId: 'COMP006', level: 5, validated: true }, { compId: 'COMP010', level: 3, validated: true }],
      keyPersonScore: 88, keyPersonLevel: 'CRITICAL', isMentor: true, isTrainer: true, performanceRating: 5, potentialRating: 5, nineBoxPosition: 'Star' },
    { id: 'EMP005', firstName: 'Lucas', lastName: 'PETIT', email: 'lucas.petit@company.com', deptId: 'DEP001', deptName: 'Engineering', jobTitle: 'Full Stack Developer', hireDate: '2022-03-01', ladderId: 'LAD01', stepIndex: 2,
      skills: [{ compId: 'COMP001', level: 3, validated: true }, { compId: 'COMP003', level: 3, validated: true }, { compId: 'COMP004', level: 3, validated: true }],
      keyPersonScore: 42, keyPersonLevel: 'MEDIUM', isMentor: false, isTrainer: false, performanceRating: 3, potentialRating: 4, nineBoxPosition: 'Future Star' },
    { id: 'EMP006', firstName: 'Emma', lastName: 'LEROY', email: 'emma.leroy@company.com', deptId: 'DEP005', deptName: 'QA', jobTitle: 'QA Lead', hireDate: '2020-11-15', ladderId: 'LAD04', stepIndex: 3,
      skills: [{ compId: 'COMP014', level: 4, validated: true }],
      keyPersonScore: 55, keyPersonLevel: 'HIGH', isMentor: true, isTrainer: false, performanceRating: 4, potentialRating: 3, nineBoxPosition: 'Workhorse' },
    { id: 'EMP007', firstName: 'Thomas', lastName: 'MOREAU', email: 'thomas.moreau@company.com', deptId: 'DEP003', deptName: 'Product', jobTitle: 'Product Manager', hireDate: '2019-02-01', ladderId: 'LAD05', stepIndex: 3,
      skills: [{ compId: 'COMP014', level: 4, validated: true }, { compId: 'COMP015', level: 4, validated: true }],
      keyPersonScore: 62, keyPersonLevel: 'HIGH', isMentor: true, isTrainer: true, performanceRating: 4, potentialRating: 4, nineBoxPosition: 'Star' },
    { id: 'EMP008', firstName: 'Camille', lastName: 'DUBOIS', email: 'camille.dubois@company.com', deptId: 'DEP002', deptName: 'Data & Analytics', jobTitle: 'Data Engineer', hireDate: '2023-01-15', ladderId: 'LAD03', stepIndex: 1,
      skills: [{ compId: 'COMP005', level: 3, validated: true }, { compId: 'COMP010', level: 3, validated: true }],
      keyPersonScore: 28, keyPersonLevel: 'LOW', isMentor: false, isTrainer: false, performanceRating: 3, potentialRating: 4, nineBoxPosition: 'Future Star' }
  ],
  campaigns: [
    { id: 'CAMP001', name: 'Entretiens Annuels 2025', type: 'annual', status: 'active', startDate: '2025-01-01', endDate: '2025-03-31', targetPopulation: 93, completed: 45, progress: 48 },
    { id: 'CAMP002', name: 'Entretiens Professionnels 2025', type: 'professional', status: 'scheduled', startDate: '2025-04-01', endDate: '2025-06-30', targetPopulation: 93, completed: 0, progress: 0 }
  ],
  interviews: [
    { id: 'INT001', campaignId: 'CAMP001', empId: 'EMP001', type: 'annual', status: 'completed', scheduledDate: '2025-01-15', signedByEmployee: true, signedByManager: true },
    { id: 'INT002', campaignId: 'CAMP001', empId: 'EMP002', type: 'annual', status: 'completed', scheduledDate: '2025-01-18', signedByEmployee: true, signedByManager: true },
    { id: 'INT003', campaignId: 'CAMP001', empId: 'EMP003', type: 'annual', status: 'scheduled', scheduledDate: '2025-01-25', signedByEmployee: false, signedByManager: false },
    { id: 'INT004', campaignId: 'CAMP001', empId: 'EMP004', type: 'annual', status: 'preparation', scheduledDate: '2025-01-28', signedByEmployee: false, signedByManager: false },
    { id: 'INT005', campaignId: 'CAMP001', empId: 'EMP005', type: 'annual', status: 'pending', scheduledDate: null, signedByEmployee: false, signedByManager: false }
  ],
  pdis: [
    { id: 'PDI001', empId: 'EMP001', title: 'Évolution Architecture Cloud', status: 'active', startDate: '2025-01-01', endDate: '2025-06-30', progress: 35,
      actions: [{ id: 'ACT001', title: 'Certification AWS', type: 'certification', status: 'in_progress', progress: 60 }, { id: 'ACT002', title: 'Formation Kubernetes', type: 'training', status: 'pending', progress: 0 }] },
    { id: 'PDI002', empId: 'EMP002', title: 'Leadership et Management', status: 'active', startDate: '2025-01-01', endDate: '2025-12-31', progress: 20,
      actions: [{ id: 'ACT003', title: 'Formation Management 3.0', type: 'training', status: 'completed', progress: 100 }, { id: 'ACT004', title: 'Coaching leadership', type: 'coaching', status: 'in_progress', progress: 40 }] },
    { id: 'PDI003', empId: 'EMP005', title: 'Montée en compétences Full Stack', status: 'active', startDate: '2025-01-01', endDate: '2025-09-30', progress: 15,
      actions: [{ id: 'ACT005', title: 'Formation React Avancé', type: 'training', status: 'in_progress', progress: 75 }] }
  ],
  openJobs: [
    { id: 'JOB001', title: 'Senior Data Engineer', deptId: 'DEP002', location: 'Paris', status: 'open', requiredCompetencies: [{ compId: 'COMP005', level: 4 }, { compId: 'COMP010', level: 4 }], applications: 3 },
    { id: 'JOB002', title: 'DevOps Lead', deptId: 'DEP004', location: 'Paris', status: 'open', requiredCompetencies: [{ compId: 'COMP007', level: 5 }, { compId: 'COMP008', level: 4 }], applications: 2 },
    { id: 'JOB003', title: 'Full Stack Developer', deptId: 'DEP001', location: 'Remote', status: 'open', requiredCompetencies: [{ compId: 'COMP001', level: 3 }, { compId: 'COMP003', level: 3 }], applications: 5 }
  ],
  ladders: [
    { id: 'LAD01', name: 'Software Engineer', deptId: 'DEP001', steps: [{ index: 0, name: 'Junior' }, { index: 1, name: 'Developer' }, { index: 2, name: 'Senior' }, { index: 3, name: 'Staff' }, { index: 4, name: 'Principal' }] },
    { id: 'LAD02', name: 'DevOps Engineer', deptId: 'DEP004', steps: [{ index: 0, name: 'Junior DevOps' }, { index: 1, name: 'DevOps Eng' }, { index: 2, name: 'Senior DevOps' }, { index: 3, name: 'DevOps Architect' }] },
    { id: 'LAD03', name: 'Data Scientist', deptId: 'DEP002', steps: [{ index: 0, name: 'Junior DS' }, { index: 1, name: 'Data Scientist' }, { index: 2, name: 'Senior DS' }, { index: 3, name: 'Lead DS' }, { index: 4, name: 'Principal DS' }] },
    { id: 'LAD04', name: 'Quality Assurance', deptId: 'DEP005', steps: [{ index: 0, name: 'QA Tester' }, { index: 1, name: 'QA Engineer' }, { index: 2, name: 'Senior QA' }, { index: 3, name: 'QA Lead' }] },
    { id: 'LAD05', name: 'Product Manager', deptId: 'DEP003', steps: [{ index: 0, name: 'Associate PM' }, { index: 1, name: 'PM' }, { index: 2, name: 'Senior PM' }, { index: 3, name: 'Director' }] }
  ],
  strategicObjectives: [
    { id: 'STRAT001', title: 'Croissance Revenu +20%', level: 'enterprise', progress: 35, owner: 'CEO' },
    { id: 'STRAT002', title: 'Excellence Technique', level: 'enterprise', progress: 42, owner: 'CTO' }
  ],
  objectives: [
    { id: 'OBJ001', empId: 'EMP001', title: 'Livrer API v2', type: 'performance', status: 'in_progress', progress: 75, weight: 30, deadline: '2025-03-31', smartScore: 95, cascadeFrom: 'STRAT002' },
    { id: 'OBJ002', empId: 'EMP001', title: 'Certification AWS', type: 'development', status: 'in_progress', progress: 60, weight: 20, deadline: '2025-06-30', smartScore: 92, cascadeFrom: null },
    { id: 'OBJ003', empId: 'EMP002', title: 'Refonte Dashboard', type: 'performance', status: 'completed', progress: 100, weight: 40, deadline: '2025-01-31', smartScore: 98, cascadeFrom: 'STRAT002' },
    { id: 'OBJ004', empId: 'EMP004', title: 'Modèle Prédictif Churn', type: 'performance', status: 'in_progress', progress: 45, weight: 50, deadline: '2025-04-30', smartScore: 90, cascadeFrom: 'STRAT001' }
  ],
  productionKPIs: [
    { id: 'KPI001', period: '2025-01', deptId: 'DEP001', utilization: 82, billableRate: 78, productivity: 4.2, quality: 94, onTime: 88 },
    { id: 'KPI002', period: '2025-01', deptId: 'DEP002', utilization: 75, billableRate: 65, productivity: 3.8, quality: 96, onTime: 92 },
    { id: 'KPI003', period: '2025-01', deptId: 'DEP004', utilization: 88, billableRate: 82, productivity: 4.5, quality: 91, onTime: 85 }
  ],
  crmaAlerts: [
    { id: 'CRMA001', indicator: 'Utilization', deptId: 'DEP002', value: 65, threshold: 70, severity: 'warning', status: 'active', createdAt: '2025-01-18' },
    { id: 'CRMA002', indicator: 'On-Time Delivery', deptId: 'DEP004', value: 85, threshold: 90, severity: 'warning', status: 'active', createdAt: '2025-01-17' }
  ],
  valorization: [
    { empId: 'EMP001', period: '2025-01', totalHours: 152, billableHours: 118, dailyRate: 650, valorizedAmount: 9672.5 },
    { empId: 'EMP002', period: '2025-01', totalHours: 160, billableHours: 136, dailyRate: 750, valorizedAmount: 12750 },
    { empId: 'EMP003', period: '2025-01', totalHours: 168, billableHours: 142, dailyRate: 600, valorizedAmount: 10650 },
    { empId: 'EMP004', period: '2025-01', totalHours: 145, billableHours: 95, dailyRate: 850, valorizedAmount: 10093.75 }
  ],
  workflows: [
    { id: 'WF001', type: 'evaluation', code: 'EVAL-2025-001', empId: 'EMP001', status: 'active', currentStep: 2, totalSteps: 4, steps: ['Auto-évaluation', 'Manager Review', 'Calibration', 'Validation'] },
    { id: 'WF002', type: 'promotion', code: 'PROMO-2025-001', empId: 'EMP002', status: 'pending', currentStep: 1, totalSteps: 5, steps: ['Demande', 'Manager', 'RH', 'Calibration', 'Validation'] },
    { id: 'WF003', type: 'pdi', code: 'PDI-2025-001', empId: 'EMP005', status: 'active', currentStep: 1, totalSteps: 3, steps: ['Création', 'Validation', 'Suivi'] },
    { id: 'WF004', type: 'mobility', code: 'MOB-2025-001', empId: 'EMP003', status: 'active', currentStep: 2, totalSteps: 4, steps: ['Candidature', 'Manager', 'RH', 'Offre'] }
  ],
  timesheets: [
    { id: 'TS001', empId: 'EMP001', empName: 'Jean DUPONT', projectName: 'Migration Cloud AWS', projectType: 'CLIENT', taskName: 'API REST', date: '2025-01-13', hours: 4, tags: ['java', 'spring-boot'] },
    { id: 'TS002', empId: 'EMP001', empName: 'Jean DUPONT', projectName: 'Migration Cloud AWS', projectType: 'CLIENT', taskName: 'Code Review', date: '2025-01-13', hours: 2, tags: ['java'], internalCategory: 'REVIEW' },
    { id: 'TS003', empId: 'EMP002', empName: 'Marie MARTIN', projectName: 'Produit Excellence', projectType: 'PRODUCT', taskName: 'Frontend', date: '2025-01-14', hours: 6, tags: ['react', 'typescript'] },
    { id: 'TS004', empId: 'EMP003', empName: 'Pierre DURAND', projectName: 'Migration Cloud AWS', projectType: 'CLIENT', taskName: 'Kubernetes', date: '2025-01-14', hours: 5, tags: ['kubernetes', 'aws'] },
    { id: 'TS005', empId: 'EMP004', empName: 'Sophie BERNARD', projectName: 'R&D Innovation IA', projectType: 'RD', taskName: 'ML Model', date: '2025-01-15', hours: 7, tags: ['python', 'machine-learning'] },
    { id: 'TS006', empId: 'EMP001', empName: 'Jean DUPONT', projectName: 'Internal', projectType: 'INTERNAL', taskName: 'Mentorat', date: '2025-01-15', hours: 2, tags: [], internalCategory: 'MENTORING' },
    { id: 'TS007', empId: 'EMP002', empName: 'Marie MARTIN', projectName: 'Internal', projectType: 'INTERNAL', taskName: 'Formation', date: '2025-01-16', hours: 3, tags: ['react'], internalCategory: 'TRAINER' }
  ],
  tagCompetencyMapping: [
    { id: 'MAP001', tagName: 'java', compId: 'COMP001', compName: 'Java', isActive: true },
    { id: 'MAP002', tagName: 'spring-boot', compId: 'COMP002', compName: 'Spring Boot', isActive: true },
    { id: 'MAP003', tagName: 'react', compId: 'COMP003', compName: 'React.js', isActive: true },
    { id: 'MAP004', tagName: 'typescript', compId: 'COMP004', compName: 'TypeScript', isActive: true },
    { id: 'MAP005', tagName: 'python', compId: 'COMP005', compName: 'Python', isActive: true },
    { id: 'MAP006', tagName: 'machine-learning', compId: 'COMP006', compName: 'Machine Learning', isActive: true },
    { id: 'MAP007', tagName: 'kubernetes', compId: 'COMP007', compName: 'Kubernetes', isActive: true },
    { id: 'MAP008', tagName: 'aws', compId: 'COMP009', compName: 'AWS Cloud', isActive: true }
  ],
  keyPersonAlerts: [
    { id: 'KPA001', empId: 'EMP004', type: 'retention_risk', severity: 'high', message: 'Ancienneté élevée sans promotion', createdAt: '2025-01-15' },
    { id: 'KPA002', empId: 'EMP002', type: 'succession_gap', severity: 'medium', message: 'Pas de successeur identifié', createdAt: '2025-01-10' }
  ],
  notifications: [
    { id: 'NOT001', type: 'interview', message: 'Entretien planifié avec Pierre DURAND', read: false },
    { id: 'NOT002', type: 'alert', message: 'Alerte CRMA: Utilization département Data', read: false },
    { id: 'NOT003', type: 'pdi', message: 'PDI de Lucas PETIT à valider', read: false }
  ],
  dashboardStats: { totalEmployees: 93, activeCompetencies: 15, avgCompetencyLevel: 3.4, pendingInterviews: 48, completedPDIs: 12, openPositions: 3, keyPersonsCritical: 4, successionCoverage: 67 }
};

// Utility functions
const getEmployee = (id) => DATA.employees.find(e => e.id === id);
const getCompetency = (id) => DATA.competencies.find(c => c.id === id);
const getDepartment = (id) => DATA.departments.find(d => d.id === id);
const getLadder = (id) => DATA.ladders.find(l => l.id === id);
const formatDate = (d) => d ? new Date(d).toLocaleDateString('fr-FR') : '-';
const formatCurrency = (a, c = 'EUR') => new Intl.NumberFormat('fr-FR', { style: 'currency', currency: c }).format(a);

// Styles
const styles = {
  sidebar: { position: 'fixed', left: 0, top: 0, width: '280px', height: '100vh', background: 'linear-gradient(180deg, #12141f 0%, #0a0b14 100%)', borderRight: '1px solid #252940', display: 'flex', flexDirection: 'column', zIndex: 100 },
  mainWrapper: { marginLeft: '280px', minHeight: '100vh', display: 'flex', flexDirection: 'column', background: '#0a0b14' },
  topbar: { position: 'sticky', top: 0, height: '64px', background: 'rgba(18,20,31,0.9)', backdropFilter: 'blur(16px)', borderBottom: '1px solid #252940', display: 'flex', alignItems: 'center', padding: '0 24px', gap: '20px', zIndex: 90 },
  mainContent: { flex: 1, padding: '24px', overflowY: 'auto' },
  card: { background: '#151829', border: '1px solid #252940', borderRadius: '12px', overflow: 'hidden' },
  cardHeader: { padding: '16px 20px', borderBottom: '1px solid #252940', display: 'flex', justifyContent: 'space-between', alignItems: 'center' },
  cardBody: { padding: '20px' },
  btn: { display: 'inline-flex', alignItems: 'center', justifyContent: 'center', gap: '8px', padding: '10px 20px', fontSize: '13px', fontWeight: 600, borderRadius: '8px', cursor: 'pointer', border: 'none', transition: 'all 0.25s' },
  btnPrimary: { background: 'linear-gradient(135deg, #00e5ff, #42a5f5)', color: '#0a0b14' },
  btnSecondary: { background: '#1a1d2e', border: '1px solid #252940', color: '#a8afc7' },
  table: { width: '100%', borderCollapse: 'collapse' },
  th: { padding: '12px 16px', textAlign: 'left', borderBottom: '1px solid #252940', fontSize: '11px', fontWeight: 700, textTransform: 'uppercase', letterSpacing: '0.5px', color: '#6b7394' },
  td: { padding: '12px 16px', borderBottom: '1px solid #252940', fontSize: '13px', color: '#a8afc7' },
  badge: { display: 'inline-flex', alignItems: 'center', padding: '4px 10px', borderRadius: '20px', fontSize: '11px', fontWeight: 600 },
  input: { width: '100%', padding: '10px 16px', background: '#1a1d2e', border: '1px solid #252940', borderRadius: '8px', fontSize: '14px', color: '#ffffff', outline: 'none' },
  select: { padding: '8px 12px', background: '#1a1d2e', border: '1px solid #252940', borderRadius: '8px', fontSize: '13px', color: '#ffffff', cursor: 'pointer' },
  navItem: { display: 'flex', alignItems: 'center', gap: '10px', padding: '9px 14px', margin: '2px 0', color: '#a8afc7', fontSize: '12px', fontWeight: 500, borderRadius: '8px', cursor: 'pointer', transition: 'all 0.25s' },
  navItemActive: { background: 'linear-gradient(90deg, rgba(0,229,255,0.12), rgba(255,0,212,0.12))', color: '#00e5ff' },
  statCard: { background: '#151829', border: '1px solid #252940', borderRadius: '12px', padding: '20px', position: 'relative', overflow: 'hidden' }
};

// Reusable Components
const Badge = ({ variant = 'default', children }) => {
  const variants = {
    default: { background: 'rgba(0,229,255,0.12)', color: '#00e5ff' },
    success: { background: 'rgba(0,255,127,0.12)', color: '#00ff7f' },
    warning: { background: 'rgba(255,152,0,0.12)', color: '#ff9800' },
    danger: { background: 'rgba(244,67,54,0.12)', color: '#f44336' },
    purple: { background: 'rgba(171,71,188,0.12)', color: '#ab47bc' },
    orange: { background: 'rgba(255,112,67,0.12)', color: '#ff7043' },
    critical: { background: 'rgba(244,67,54,0.2)', color: '#f44336' },
    high: { background: 'rgba(255,152,0,0.2)', color: '#ff9800' },
    medium: { background: 'rgba(0,229,255,0.2)', color: '#00e5ff' },
    low: { background: 'rgba(76,175,80,0.2)', color: '#4caf50' }
  };
  return <span style={{ ...styles.badge, ...variants[variant] }}>{children}</span>;
};

const ProgressBar = ({ value, color = '#00e5ff', height = 8 }) => (
  <div style={{ height, background: '#252940', borderRadius: '4px', overflow: 'hidden' }}>
    <div style={{ height: '100%', width: `${Math.min(value, 100)}%`, background: color, borderRadius: '4px', transition: 'width 0.3s' }} />
  </div>
);

const StatCard = ({ title, value, icon: Icon, color = '#00e5ff', trend, subtitle }) => (
  <div style={styles.statCard}>
    <div style={{ position: 'absolute', top: 0, left: 0, right: 0, height: '3px', background: color }} />
    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
      <div>
        <div style={{ fontFamily: 'Space Grotesk, sans-serif', fontSize: '32px', fontWeight: 700, marginBottom: '4px', color }}>{value}</div>
        <div style={{ fontSize: '12px', color: '#6b7394', textTransform: 'uppercase', letterSpacing: '1px' }}>{title}</div>
        {subtitle && <div style={{ fontSize: '11px', color: '#6b7394', marginTop: '4px' }}>{subtitle}</div>}
      </div>
      <div style={{ width: '48px', height: '48px', background: `${color}15`, borderRadius: '12px', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
        {Icon && <Icon size={24} color={color} />}
      </div>
    </div>
    {trend !== undefined && (
      <div style={{ display: 'flex', alignItems: 'center', gap: '4px', marginTop: '12px', fontSize: '12px', color: trend >= 0 ? '#00ff7f' : '#f44336' }}>
        {trend >= 0 ? <ArrowUp size={14} /> : <ArrowDown size={14} />}
        <span>{Math.abs(trend)}% vs mois précédent</span>
      </div>
    )}
  </div>
);

const Avatar = ({ name, size = 40, color }) => {
  const initials = name?.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2) || '??';
  const bgColor = color || `hsl(${name?.charCodeAt(0) * 10 || 0}, 70%, 50%)`;
  return (
    <div style={{ width: size, height: size, borderRadius: '8px', background: bgColor, display: 'flex', alignItems: 'center', justifyContent: 'center', fontWeight: 600, fontSize: size * 0.35, color: '#0a0b14' }}>
      {initials}
    </div>
  );
};

const Modal = ({ isOpen, onClose, title, children, size = 'medium' }) => {
  if (!isOpen) return null;
  const widths = { small: '400px', medium: '600px', large: '800px' };
  return (
    <div style={{ position: 'fixed', top: 0, left: 0, right: 0, bottom: 0, background: 'rgba(0,0,0,0.8)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000 }} onClick={onClose}>
      <div style={{ background: '#151829', border: '1px solid #252940', borderRadius: '16px', width: '90%', maxWidth: widths[size], maxHeight: '80vh', overflow: 'auto' }} onClick={e => e.stopPropagation()}>
        <div style={{ ...styles.cardHeader, borderBottom: '1px solid #252940' }}>
          <h3 style={{ fontSize: '16px', fontWeight: 600, color: '#ffffff' }}>{title}</h3>
          <button onClick={onClose} style={{ background: 'none', border: 'none', color: '#6b7394', cursor: 'pointer' }}><X size={20} /></button>
        </div>
        <div style={{ padding: '20px' }}>{children}</div>
      </div>
    </div>
  );
};

const Tabs = ({ tabs, activeTab, onChange }) => (
  <div style={{ display: 'flex', gap: '4px', padding: '4px', background: '#1a1d2e', borderRadius: '8px', marginBottom: '20px' }}>
    {tabs.map(tab => (
      <button key={tab.id} onClick={() => onChange(tab.id)} style={{ ...styles.btn, padding: '8px 16px', background: activeTab === tab.id ? 'linear-gradient(135deg, #00e5ff, #42a5f5)' : 'transparent', color: activeTab === tab.id ? '#0a0b14' : '#6b7394' }}>
        {tab.icon && <tab.icon size={16} />}{tab.label}
      </button>
    ))}
  </div>
);

// Navigation
const navSections = [
  { title: 'Dashboard', items: [{ id: 'dashboard', label: 'Vue d\'ensemble', icon: Home, epic: null }] },
  { title: 'Compétences', items: [{ id: 'referentiel', label: 'Référentiel', icon: Grid, epic: 1, badge: DATA.competencies.length }, { id: 'profils', label: 'Profils', icon: Users, epic: 2 }] },
  { title: 'Performance', items: [{ id: 'entretiens', label: 'Entretiens', icon: Calendar, epic: 3 }, { id: 'objectifs', label: 'Objectifs SMART', icon: Target, epic: 13 }] },
  { title: 'Développement', items: [{ id: 'pdi', label: 'PDI', icon: TrendingUp, epic: 5 }, { id: 'ladders', label: 'Career Ladders', icon: Layers, epic: 12 }] },
  { title: 'Talents', items: [{ id: 'mobilite', label: 'Mobilité Interne', icon: MapPin, epic: 6 }, { id: 'talents', label: 'Revue des Talents', icon: Star, epic: 7 }, { id: 'keypersons', label: 'Personnes Clés', icon: Shield, epic: 10 }] },
  { title: 'Production', items: [{ id: 'timesheets', label: 'Corrélation Timesheet', icon: Clock, epic: 11 }, { id: 'production', label: 'Production Monitoring', icon: Activity, epic: 18 }] },
  { title: 'Administration', items: [{ id: 'workflows', label: 'Workflows', icon: GitMerge, epic: 15 }, { id: 'analytics', label: 'Analytics', icon: BarChart2, epic: 8 }] }
];

const Sidebar = ({ activePage, setActivePage }) => (
  <div style={styles.sidebar}>
    <div style={{ padding: '20px', borderBottom: '1px solid #252940', display: 'flex', alignItems: 'center', gap: '14px' }}>
      <div style={{ width: '46px', height: '46px', background: 'linear-gradient(135deg, #00e5ff, #ff00d4)', borderRadius: '12px', display: 'flex', alignItems: 'center', justifyContent: 'center', fontWeight: 700, fontSize: '20px', color: '#0a0b14', boxShadow: '0 0 30px rgba(0,229,255,0.35)' }}>E</div>
      <div>
        <div style={{ fontFamily: 'Space Grotesk, sans-serif', fontSize: '18px', fontWeight: 700, background: 'linear-gradient(90deg, #00e5ff, #ff00d4)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent' }}>Excellence PM</div>
        <div style={{ fontSize: '10px', color: '#00e5ff', textTransform: 'uppercase', letterSpacing: '2px' }}>v8.1 • 18 Epics</div>
      </div>
    </div>
    <div style={{ flex: 1, overflowY: 'auto', padding: '12px 0' }}>
      {navSections.map((section, idx) => (
        <div key={idx} style={{ marginBottom: '4px' }}>
          <div style={{ padding: '10px 20px 6px', fontSize: '9px', fontWeight: 700, textTransform: 'uppercase', letterSpacing: '1.5px', color: '#6b7394' }}>{section.title}</div>
          <div style={{ padding: '0 8px' }}>
            {section.items.map(item => (
              <div key={item.id} onClick={() => setActivePage(item.id)} style={{ ...styles.navItem, ...(activePage === item.id ? styles.navItemActive : {}), position: 'relative' }}>
                {activePage === item.id && <div style={{ position: 'absolute', left: 0, top: '50%', transform: 'translateY(-50%)', width: '3px', height: '24px', background: 'linear-gradient(180deg, #00e5ff, #ff00d4)', borderRadius: '0 3px 3px 0' }} />}
                <item.icon size={18} /><span>{item.label}</span>
                {item.badge && <span style={{ marginLeft: 'auto', background: '#1a1d2e', color: '#6b7394', fontSize: '9px', fontWeight: 700, padding: '2px 7px', borderRadius: '10px' }}>{item.badge}</span>}
              </div>
            ))}
          </div>
        </div>
      ))}
    </div>
    <div style={{ padding: '16px 20px', borderTop: '1px solid #252940', display: 'flex', alignItems: 'center', gap: '12px' }}>
      <Avatar name="Admin RH" color="linear-gradient(135deg, #00e5ff, #ab47bc)" />
      <div><div style={{ fontSize: '13px', fontWeight: 600, color: '#ffffff' }}>Admin RH</div><div style={{ fontSize: '11px', color: '#00e5ff' }}>Administrateur</div></div>
    </div>
  </div>
);

const Topbar = ({ activePage, persona, setPersona }) => {
  const currentSection = navSections.flatMap(s => s.items).find(i => i.id === activePage);
  return (
    <div style={styles.topbar}>
      <div style={{ fontSize: '14px', color: '#a8afc7' }}>
        <span>{navSections.find(s => s.items.some(i => i.id === activePage))?.title}</span><span style={{ margin: '0 8px' }}>›</span>
        <strong style={{ color: '#ffffff' }}>{currentSection?.label}</strong>
        {currentSection?.epic && <span style={{ marginLeft: '12px', fontSize: '11px', color: '#6b7394' }}>Epic {currentSection.epic}</span>}
      </div>
      <div style={{ position: 'relative', width: '280px' }}>
        <Search size={16} style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: '#6b7394' }} />
        <input type="text" placeholder="Rechercher..." style={{ ...styles.input, paddingLeft: '40px' }} />
      </div>
      <div style={{ flex: 1 }} />
      <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
        <label style={{ fontSize: '11px', color: '#6b7394', textTransform: 'uppercase' }}>Persona:</label>
        <select value={persona} onChange={e => setPersona(e.target.value)} style={styles.select}>
          <option value="admin">Admin RH</option><option value="manager">Manager</option><option value="employee">Collaborateur</option>
        </select>
      </div>
      <div style={{ position: 'relative', width: '38px', height: '38px', borderRadius: '8px', display: 'flex', alignItems: 'center', justifyContent: 'center', background: '#1a1d2e', border: '1px solid #252940', cursor: 'pointer' }}>
        <Bell size={18} color="#a8afc7" />
        <div style={{ position: 'absolute', top: '6px', right: '6px', width: '8px', height: '8px', background: '#f44336', borderRadius: '50%' }} />
      </div>
    </div>
  );
};

// Dashboard Page
const DashboardPage = () => {
  const stats = DATA.dashboardStats;
  const competencyDistribution = DATA.categories.map(cat => ({ name: cat.name, value: DATA.competencies.filter(c => c.category === cat.name).length, color: cat.color }));
  const keyPersonDistribution = [
    { name: 'Critical', value: DATA.employees.filter(e => e.keyPersonLevel === 'CRITICAL').length, color: '#f44336' },
    { name: 'High', value: DATA.employees.filter(e => e.keyPersonLevel === 'HIGH').length, color: '#ff9800' },
    { name: 'Medium', value: DATA.employees.filter(e => e.keyPersonLevel === 'MEDIUM').length, color: '#00e5ff' },
    { name: 'Low', value: DATA.employees.filter(e => e.keyPersonLevel === 'LOW').length, color: '#4caf50' }
  ];
  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div>
          <h1 style={{ fontFamily: 'Space Grotesk, sans-serif', fontSize: '28px', fontWeight: 700, background: 'linear-gradient(90deg, #ffffff, #00e5ff)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent', marginBottom: '4px' }}>Excellence Performance Management</h1>
          <p style={{ fontSize: '14px', color: '#6b7394' }}>Architecture Simplifiée v8.1 • 18 Epics • 230 User Stories • 1768 SP</p>
        </div>
        <div style={{ display: 'flex', gap: '12px' }}>
          <button style={{ ...styles.btn, ...styles.btnPrimary }}><Download size={16} /> Exporter</button>
          <button style={{ ...styles.btn, ...styles.btnSecondary }}><RefreshCw size={16} /> Actualiser</button>
        </div>
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '16px', marginBottom: '24px' }}>
        <StatCard title="Collaborateurs" value={stats.totalEmployees} icon={Users} color="#00e5ff" trend={5} />
        <StatCard title="Compétences" value={stats.activeCompetencies} icon={Award} color="#ff00d4" />
        <StatCard title="Entretiens en cours" value={stats.pendingInterviews} icon={Calendar} color="#00ff7f" />
        <StatCard title="Postes ouverts" value={stats.openPositions} icon={Briefcase} color="#ff7043" />
        <StatCard title="Key Persons Critical" value={stats.keyPersonsCritical} icon={Shield} color="#f44336" />
        <StatCard title="Couverture Succession" value={`${stats.successionCoverage}%`} icon={GitBranch} color="#ab47bc" />
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '20px', marginBottom: '24px' }}>
        <div style={styles.card}>
          <div style={styles.cardHeader}><span style={{ fontSize: '14px', fontWeight: 600, color: '#ffffff' }}>Compétences par Catégorie</span></div>
          <div style={styles.cardBody}>
            <ResponsiveContainer width="100%" height={250}>
              <PieChart><Pie data={competencyDistribution} cx="50%" cy="50%" innerRadius={60} outerRadius={90} dataKey="value" label={({name, value}) => `${name} (${value})`}>
                {competencyDistribution.map((entry, index) => <Cell key={index} fill={entry.color} />)}
              </Pie><Tooltip contentStyle={{ background: '#151829', border: '1px solid #252940', borderRadius: '8px' }} /></PieChart>
            </ResponsiveContainer>
          </div>
        </div>
        <div style={styles.card}>
          <div style={styles.cardHeader}><span style={{ fontSize: '14px', fontWeight: 600, color: '#ffffff' }}>Key Persons Distribution</span></div>
          <div style={styles.cardBody}>
            <ResponsiveContainer width="100%" height={250}>
              <BarChart data={keyPersonDistribution}><CartesianGrid strokeDasharray="3 3" stroke="#252940" /><XAxis dataKey="name" stroke="#6b7394" fontSize={12} /><YAxis stroke="#6b7394" fontSize={12} /><Tooltip contentStyle={{ background: '#151829', border: '1px solid #252940', borderRadius: '8px' }} /><Bar dataKey="value" radius={[4, 4, 0, 0]}>{keyPersonDistribution.map((entry, index) => <Cell key={index} fill={entry.color} />)}</Bar></BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>
      <div style={styles.card}>
        <div style={styles.cardHeader}><span style={{ fontSize: '14px', fontWeight: 600, color: '#ffffff' }}>Collaborateurs Récents</span></div>
        <table style={styles.table}>
          <thead><tr><th style={styles.th}>Collaborateur</th><th style={styles.th}>Département</th><th style={styles.th}>Poste</th><th style={styles.th}>Key Person</th><th style={styles.th}>Nine-Box</th></tr></thead>
          <tbody>
            {DATA.employees.slice(0, 5).map(emp => (
              <tr key={emp.id}>
                <td style={styles.td}><div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}><Avatar name={`${emp.firstName} ${emp.lastName}`} size={32} /><span style={{ color: '#ffffff' }}>{emp.firstName} {emp.lastName}</span></div></td>
                <td style={styles.td}>{emp.deptName}</td><td style={styles.td}>{emp.jobTitle}</td>
                <td style={styles.td}><Badge variant={emp.keyPersonLevel?.toLowerCase()}>{emp.keyPersonLevel} ({emp.keyPersonScore})</Badge></td>
                <td style={styles.td}><Badge variant={emp.nineBoxPosition === 'Star' ? 'success' : 'default'}>{emp.nineBoxPosition}</Badge></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};

// Epic 1 - Référentiel
const ReferentielPage = () => {
  const [searchTerm, setSearchTerm] = useState('');
  const [categoryFilter, setCategoryFilter] = useState('all');
  const [showModal, setShowModal] = useState(false);
  const filteredCompetencies = DATA.competencies.filter(comp => {
    const matchesSearch = comp.name.toLowerCase().includes(searchTerm.toLowerCase()) || comp.code.toLowerCase().includes(searchTerm.toLowerCase());
    const matchesCategory = categoryFilter === 'all' || comp.category === categoryFilter;
    return matchesSearch && matchesCategory;
  });
  const uniqueCategories = [...new Set(DATA.competencies.map(c => c.category))];
  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div><h1 style={{ fontFamily: 'Space Grotesk, sans-serif', fontSize: '28px', fontWeight: 700, background: 'linear-gradient(90deg, #ffffff, #00e5ff)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent', marginBottom: '4px' }}>Référentiel de Compétences</h1><p style={{ fontSize: '14px', color: '#6b7394' }}>Epic 1 • {DATA.competencies.length} compétences</p></div>
        <div style={{ display: 'flex', gap: '12px' }}><button style={{ ...styles.btn, ...styles.btnPrimary }} onClick={() => setShowModal(true)}><Plus size={16} /> Nouvelle Compétence</button></div>
      </div>
      <div style={{ display: 'flex', gap: '16px', marginBottom: '24px' }}>
        <div style={{ position: 'relative', flex: 1, maxWidth: '400px' }}><Search size={16} style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: '#6b7394' }} /><input type="text" placeholder="Rechercher..." value={searchTerm} onChange={e => setSearchTerm(e.target.value)} style={{ ...styles.input, paddingLeft: '40px' }} /></div>
        <select value={categoryFilter} onChange={e => setCategoryFilter(e.target.value)} style={styles.select}><option value="all">Toutes les catégories</option>{uniqueCategories.map(cat => <option key={cat} value={cat}>{cat}</option>)}</select>
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(150px, 1fr))', gap: '12px', marginBottom: '24px' }}>
        {DATA.categories.map(cat => (
          <div key={cat.id} onClick={() => setCategoryFilter(cat.name)} style={{ ...styles.statCard, cursor: 'pointer', padding: '16px', border: categoryFilter === cat.name ? `1px solid ${cat.color}` : '1px solid #252940' }}>
            <div style={{ position: 'absolute', top: 0, left: 0, right: 0, height: '3px', background: cat.color }} />
            <div style={{ fontSize: '24px', fontWeight: 700, color: cat.color, marginBottom: '4px' }}>{cat.count}</div>
            <div style={{ fontSize: '11px', color: '#6b7394', textTransform: 'uppercase' }}>{cat.name}</div>
          </div>
        ))}
      </div>
      <div style={styles.card}>
        <div style={styles.cardHeader}><span style={{ fontSize: '14px', fontWeight: 600, color: '#ffffff' }}>Compétences ({filteredCompetencies.length})</span></div>
        <table style={styles.table}>
          <thead><tr><th style={styles.th}>Code</th><th style={styles.th}>Nom</th><th style={styles.th}>Catégorie</th><th style={styles.th}>Domaine</th><th style={styles.th}>Niveau Max</th><th style={styles.th}>Critique</th><th style={styles.th}>Actions</th></tr></thead>
          <tbody>
            {filteredCompetencies.map(comp => (
              <tr key={comp.id}>
                <td style={{ ...styles.td, fontFamily: 'monospace', color: '#00e5ff' }}>{comp.code}</td>
                <td style={{ ...styles.td, fontWeight: 500, color: '#ffffff' }}>{comp.name}</td>
                <td style={styles.td}><Badge variant="default">{comp.category}</Badge></td>
                <td style={styles.td}>{comp.domain}</td>
                <td style={styles.td}><div style={{ display: 'flex', gap: '2px' }}>{[1,2,3,4,5].map(level => <div key={level} style={{ width: '16px', height: '16px', borderRadius: '4px', background: level <= comp.level ? '#00e5ff' : '#252940' }} />)}</div></td>
                <td style={styles.td}>{comp.isCritical ? <Badge variant="danger">Critique</Badge> : <Badge variant="low">Standard</Badge>}</td>
                <td style={styles.td}><div style={{ display: 'flex', gap: '8px' }}><button style={{ background: 'none', border: 'none', cursor: 'pointer', color: '#00e5ff' }}><Eye size={16} /></button><button style={{ background: 'none', border: 'none', cursor: 'pointer', color: '#ff9800' }}><Edit2 size={16} /></button></div></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <Modal isOpen={showModal} onClose={() => setShowModal(false)} title="Nouvelle Compétence">
        <div style={{ display: 'grid', gap: '16px' }}>
          <div><label style={{ display: 'block', fontSize: '12px', color: '#6b7394', marginBottom: '6px' }}>Code</label><input type="text" style={styles.input} placeholder="Ex: JAVA" /></div>
          <div><label style={{ display: 'block', fontSize: '12px', color: '#6b7394', marginBottom: '6px' }}>Nom</label><input type="text" style={styles.input} placeholder="Nom de la compétence" /></div>
          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', marginTop: '8px' }}><button style={{ ...styles.btn, ...styles.btnSecondary }} onClick={() => setShowModal(false)}>Annuler</button><button style={{ ...styles.btn, ...styles.btnPrimary }}><Save size={16} /> Enregistrer</button></div>
        </div>
      </Modal>
    </div>
  );
};

// Epic 2 - Profils
const ProfilsPage = () => {
  const [selectedEmp, setSelectedEmp] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const filteredEmployees = DATA.employees.filter(emp => `${emp.firstName} ${emp.lastName}`.toLowerCase().includes(searchTerm.toLowerCase()));
  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div><h1 style={{ fontFamily: 'Space Grotesk, sans-serif', fontSize: '28px', fontWeight: 700, background: 'linear-gradient(90deg, #ffffff, #00e5ff)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent', marginBottom: '4px' }}>Profils de Compétences</h1><p style={{ fontSize: '14px', color: '#6b7394' }}>Epic 2 • {DATA.employees.length} collaborateurs</p></div>
      </div>
      <div style={{ position: 'relative', maxWidth: '400px', marginBottom: '24px' }}><Search size={16} style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: '#6b7394' }} /><input type="text" placeholder="Rechercher un collaborateur..." value={searchTerm} onChange={e => setSearchTerm(e.target.value)} style={{ ...styles.input, paddingLeft: '40px' }} /></div>
      <div style={{ display: 'grid', gridTemplateColumns: selectedEmp ? '350px 1fr' : '1fr', gap: '24px' }}>
        <div style={styles.card}>
          <div style={styles.cardHeader}><span style={{ fontSize: '14px', fontWeight: 600, color: '#ffffff' }}>Collaborateurs</span></div>
          <div style={{ maxHeight: '600px', overflowY: 'auto' }}>
            {filteredEmployees.map(emp => (
              <div key={emp.id} onClick={() => setSelectedEmp(emp)} style={{ padding: '16px 20px', display: 'flex', alignItems: 'center', gap: '12px', borderBottom: '1px solid #252940', cursor: 'pointer', background: selectedEmp?.id === emp.id ? 'rgba(0,229,255,0.1)' : 'transparent' }}>
                <Avatar name={`${emp.firstName} ${emp.lastName}`} />
                <div style={{ flex: 1 }}><div style={{ fontSize: '14px', fontWeight: 600, color: '#ffffff' }}>{emp.firstName} {emp.lastName}</div><div style={{ fontSize: '12px', color: '#6b7394' }}>{emp.jobTitle}</div></div>
                <Badge variant={emp.keyPersonLevel?.toLowerCase()}>{emp.keyPersonScore}</Badge>
              </div>
            ))}
          </div>
        </div>
        {selectedEmp && (
          <div style={{ display: 'grid', gap: '20px' }}>
            <div style={styles.card}>
              <div style={{ ...styles.cardBody, display: 'flex', gap: '24px', alignItems: 'flex-start' }}>
                <Avatar name={`${selectedEmp.firstName} ${selectedEmp.lastName}`} size={80} />
                <div style={{ flex: 1 }}>
                  <h2 style={{ fontSize: '24px', fontWeight: 700, color: '#ffffff', marginBottom: '4px' }}>{selectedEmp.firstName} {selectedEmp.lastName}</h2>
                  <p style={{ fontSize: '14px', color: '#00e5ff', marginBottom: '12px' }}>{selectedEmp.jobTitle}</p>
                  <div style={{ display: 'flex', gap: '24px', flexWrap: 'wrap' }}><div><span style={{ color: '#6b7394' }}>Département:</span> <span style={{ color: '#a8afc7' }}>{selectedEmp.deptName}</span></div><div><span style={{ color: '#6b7394' }}>Depuis:</span> <span style={{ color: '#a8afc7' }}>{formatDate(selectedEmp.hireDate)}</span></div></div>
                </div>
                <div style={{ textAlign: 'right' }}><Badge variant={selectedEmp.keyPersonLevel?.toLowerCase()}>{selectedEmp.keyPersonLevel}</Badge><div style={{ fontSize: '32px', fontWeight: 700, color: '#00e5ff', marginTop: '8px' }}>{selectedEmp.keyPersonScore}</div><div style={{ fontSize: '11px', color: '#6b7394' }}>Key Person Score</div></div>
              </div>
            </div>
            <div style={styles.card}>
              <div style={styles.cardHeader}><span style={{ fontSize: '14px', fontWeight: 600, color: '#ffffff' }}>Compétences ({selectedEmp.skills?.length || 0})</span><button style={{ ...styles.btn, ...styles.btnSecondary, padding: '6px 12px', fontSize: '12px' }}><Plus size={14} /> Ajouter</button></div>
              <div style={{ maxHeight: '300px', overflowY: 'auto' }}>
                {selectedEmp.skills?.map(skill => {
                  const comp = getCompetency(skill.compId);
                  return (
                    <div key={skill.compId} style={{ padding: '12px 20px', borderBottom: '1px solid #252940', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <div><div style={{ fontSize: '13px', color: '#ffffff' }}>{comp?.name}</div><div style={{ fontSize: '11px', color: '#6b7394' }}>{comp?.category}</div></div>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}><div style={{ display: 'flex', gap: '2px' }}>{[1,2,3,4,5].map(level => <div key={level} style={{ width: '12px', height: '12px', borderRadius: '2px', background: level <= skill.level ? '#00e5ff' : '#252940' }} />)}</div>{skill.validated && <CheckCircle size={14} color="#00ff7f" />}</div>
                    </div>
                  );
                })}
              </div>
            </div>
            <div style={styles.card}>
              <div style={styles.cardHeader}><span style={{ fontSize: '14px', fontWeight: 600, color: '#ffffff' }}>Career Ladder</span></div>
              <div style={styles.cardBody}>
                {(() => {
                  const ladder = getLadder(selectedEmp.ladderId);
                  return ladder ? (
                    <div><h4 style={{ color: '#00e5ff', marginBottom: '12px' }}>{ladder.name}</h4>
                      <div style={{ display: 'flex', gap: '4px' }}>
                        {ladder.steps.map((step, idx) => (
                          <div key={idx} style={{ flex: 1, padding: '12px', borderRadius: '8px', background: idx === selectedEmp.stepIndex ? 'linear-gradient(135deg, #00e5ff, #42a5f5)' : '#1a1d2e', color: idx === selectedEmp.stepIndex ? '#0a0b14' : '#6b7394', textAlign: 'center', fontSize: '11px', fontWeight: 600 }}>{step.name}</div>
                        ))}
                      </div>
                    </div>
                  ) : <span style={{ color: '#6b7394' }}>Non assigné</span>;
                })()}
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

// Epic 3 - Entretiens
const EntretiensPage = () => {
  const [activeTab, setActiveTab] = useState('campaigns');
  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div><h1 style={{ fontFamily: 'Space Grotesk, sans-serif', fontSize: '28px', fontWeight: 700, background: 'linear-gradient(90deg, #ffffff, #00e5ff)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent', marginBottom: '4px' }}>Entretiens & Campagnes</h1><p style={{ fontSize: '14px', color: '#6b7394' }}>Epic 3 • {DATA.campaigns.length} campagnes</p></div>
        <button style={{ ...styles.btn, ...styles.btnPrimary }}><Plus size={16} /> Nouvelle Campagne</button>
      </div>
      <Tabs tabs={[{ id: 'campaigns', label: 'Campagnes', icon: Calendar }, { id: 'interviews', label: 'Entretiens', icon: Users }]} activeTab={activeTab} onChange={setActiveTab} />
      {activeTab === 'campaigns' && (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(350px, 1fr))', gap: '20px' }}>
          {DATA.campaigns.map(campaign => (
            <div key={campaign.id} style={styles.card}>
              <div style={{ position: 'absolute', top: 0, left: 0, right: 0, height: '3px', background: campaign.status === 'active' ? '#00ff7f' : '#00e5ff' }} />
              <div style={styles.cardBody}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '16px' }}><div><h3 style={{ fontSize: '16px', fontWeight: 600, color: '#ffffff', marginBottom: '4px' }}>{campaign.name}</h3><Badge variant={campaign.status === 'active' ? 'success' : 'default'}>{campaign.status}</Badge></div><div style={{ textAlign: 'right' }}><div style={{ fontSize: '28px', fontWeight: 700, color: '#00e5ff' }}>{campaign.progress}%</div><div style={{ fontSize: '11px', color: '#6b7394' }}>Avancement</div></div></div>
                <ProgressBar value={campaign.progress} color="#00ff7f" />
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '12px', marginTop: '16px' }}><div style={{ textAlign: 'center', padding: '8px', background: '#1a1d2e', borderRadius: '8px' }}><div style={{ fontSize: '18px', fontWeight: 600, color: '#ffffff' }}>{campaign.targetPopulation}</div><div style={{ fontSize: '10px', color: '#6b7394' }}>Cible</div></div><div style={{ textAlign: 'center', padding: '8px', background: '#1a1d2e', borderRadius: '8px' }}><div style={{ fontSize: '18px', fontWeight: 600, color: '#00ff7f' }}>{campaign.completed}</div><div style={{ fontSize: '10px', color: '#6b7394' }}>Complétés</div></div><div style={{ textAlign: 'center', padding: '8px', background: '#1a1d2e', borderRadius: '8px' }}><div style={{ fontSize: '18px', fontWeight: 600, color: '#ff9800' }}>{campaign.targetPopulation - campaign.completed}</div><div style={{ fontSize: '10px', color: '#6b7394' }}>Restants</div></div></div>
                <div style={{ fontSize: '12px', color: '#6b7394', marginTop: '16px' }}>📅 {formatDate(campaign.startDate)} → {formatDate(campaign.endDate)}</div>
              </div>
            </div>
          ))}
        </div>
      )}
      {activeTab === 'interviews' && (
        <div style={styles.card}>
          <table style={styles.table}>
            <thead><tr><th style={styles.th}>Collaborateur</th><th style={styles.th}>Type</th><th style={styles.th}>Date</th><th style={styles.th}>Statut</th><th style={styles.th}>Signatures</th></tr></thead>
            <tbody>
              {DATA.interviews.map(interview => {
                const emp = getEmployee(interview.empId);
                return (
                  <tr key={interview.id}>
                    <td style={styles.td}><div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}><Avatar name={`${emp?.firstName} ${emp?.lastName}`} size={32} /><span style={{ color: '#ffffff' }}>{emp?.firstName} {emp?.lastName}</span></div></td>
                    <td style={styles.td}><Badge variant="default">{interview.type}</Badge></td>
                    <td style={styles.td}>{formatDate(interview.scheduledDate)}</td>
                    <td style={styles.td}><Badge variant={interview.status === 'completed' ? 'success' : interview.status === 'scheduled' ? 'default' : 'warning'}>{interview.status}</Badge></td>
                    <td style={styles.td}><div style={{ display: 'flex', gap: '8px' }}><div style={{ color: interview.signedByEmployee ? '#00ff7f' : '#6b7394' }}>{interview.signedByEmployee ? <CheckCircle size={16} /> : <Clock size={16} />}</div><div style={{ color: interview.signedByManager ? '#00ff7f' : '#6b7394' }}>{interview.signedByManager ? <CheckCircle size={16} /> : <Clock size={16} />}</div></div></td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};

// Epic 10 - Key Persons
const KeyPersonsPage = () => {
  const keyPersons = DATA.employees.map(emp => ({ ...emp, score: emp.keyPersonScore, level: emp.keyPersonLevel })).sort((a, b) => b.score - a.score);
  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div><h1 style={{ fontFamily: 'Space Grotesk, sans-serif', fontSize: '28px', fontWeight: 700, background: 'linear-gradient(90deg, #ffffff, #f44336)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent', marginBottom: '4px' }}>Personnes Clés</h1><p style={{ fontSize: '14px', color: '#6b7394' }}>Epic 10 • Scoring 4 axes</p></div>
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '16px', marginBottom: '24px' }}>
        <StatCard title="Critical" value={keyPersons.filter(k => k.level === 'CRITICAL').length} icon={AlertTriangle} color="#f44336" />
        <StatCard title="High" value={keyPersons.filter(k => k.level === 'HIGH').length} icon={Shield} color="#ff9800" />
        <StatCard title="Medium" value={keyPersons.filter(k => k.level === 'MEDIUM').length} icon={Star} color="#00e5ff" />
        <StatCard title="Low" value={keyPersons.filter(k => k.level === 'LOW').length} icon={User} color="#4caf50" />
      </div>
      <div style={{ ...styles.card, marginBottom: '24px' }}>
        <div style={styles.cardHeader}><span style={{ fontSize: '14px', fontWeight: 600, color: '#ffffff' }}>Algorithme de Scoring 4 Axes (RG-KP-01)</span></div>
        <div style={{ ...styles.cardBody, display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '16px' }}>
          {[{ name: 'Criticité', weight: 35, color: '#f44336', desc: 'Compétences critiques niveau 4+' }, { name: 'Rareté', weight: 25, color: '#ff9800', desc: 'Indice HHI de concentration' }, { name: 'Impact', weight: 25, color: '#00e5ff', desc: 'Mentoring ×1.5, Training ×1.3' }, { name: 'Risque', weight: 15, color: '#ab47bc', desc: 'Ancienneté, évolution carrière' }].map(axis => (
            <div key={axis.name} style={{ textAlign: 'center', padding: '16px', background: '#1a1d2e', borderRadius: '8px' }}><div style={{ fontSize: '24px', fontWeight: 700, color: axis.color }}>{axis.weight}%</div><div style={{ fontSize: '14px', color: '#ffffff', marginBottom: '4px' }}>{axis.name}</div><div style={{ fontSize: '11px', color: '#6b7394' }}>{axis.desc}</div></div>
          ))}
        </div>
      </div>
      <div style={styles.card}>
        <table style={styles.table}>
          <thead><tr><th style={styles.th}>Rang</th><th style={styles.th}>Collaborateur</th><th style={styles.th}>Score</th><th style={styles.th}>Niveau</th><th style={styles.th}>Mentor</th><th style={styles.th}>Trainer</th></tr></thead>
          <tbody>
            {keyPersons.map((kp, idx) => (
              <tr key={kp.id}>
                <td style={{ ...styles.td, fontWeight: 700, color: idx < 3 ? '#ffca28' : '#6b7394' }}>#{idx + 1}</td>
                <td style={styles.td}><div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}><Avatar name={`${kp.firstName} ${kp.lastName}`} size={36} /><div><div style={{ color: '#ffffff', fontWeight: 500 }}>{kp.firstName} {kp.lastName}</div><div style={{ fontSize: '11px', color: '#6b7394' }}>{kp.jobTitle}</div></div></div></td>
                <td style={styles.td}><div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}><span style={{ fontSize: '20px', fontWeight: 700, color: kp.level === 'CRITICAL' ? '#f44336' : kp.level === 'HIGH' ? '#ff9800' : '#00e5ff' }}>{kp.keyPersonScore}</span><div style={{ width: '60px' }}><ProgressBar value={kp.keyPersonScore} color={kp.level === 'CRITICAL' ? '#f44336' : kp.level === 'HIGH' ? '#ff9800' : '#00e5ff'} /></div></div></td>
                <td style={styles.td}><Badge variant={kp.level?.toLowerCase()}>{kp.level}</Badge></td>
                <td style={styles.td}>{kp.isMentor ? <CheckCircle size={18} color="#00ff7f" /> : <X size={18} color="#6b7394" />}</td>
                <td style={styles.td}>{kp.isTrainer ? <CheckCircle size={18} color="#00ff7f" /> : <X size={18} color="#6b7394" />}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};

// Epic 18 - Production Monitoring
const ProductionPage = () => {
  const [activeTab, setActiveTab] = useState('kpis');
  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div><h1 style={{ fontFamily: 'Space Grotesk, sans-serif', fontSize: '28px', fontWeight: 700, background: 'linear-gradient(90deg, #ffffff, #ff7043)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent', marginBottom: '4px' }}>Production Monitoring</h1><p style={{ fontSize: '14px', color: '#6b7394' }}>Epic 18 • CRMA • KPIs • Valorisation</p></div>
      </div>
      <Tabs tabs={[{ id: 'kpis', label: 'KPIs', icon: Activity }, { id: 'valorisation', label: 'Valorisation', icon: DollarSign }, { id: 'crma', label: 'Alertes CRMA', icon: AlertTriangle }]} activeTab={activeTab} onChange={setActiveTab} />
      {activeTab === 'kpis' && (
        <><div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '16px', marginBottom: '24px' }}><StatCard title="Utilisation Moyenne" value="82%" icon={Activity} color="#00e5ff" trend={3} /><StatCard title="Taux Facturable" value="75%" icon={DollarSign} color="#00ff7f" trend={-2} /><StatCard title="Productivité" value="4.2" icon={Zap} color="#ff7043" subtitle="SP/jour" /><StatCard title="Qualité" value="94%" icon={CheckCircle} color="#ab47bc" /></div>
        <div style={styles.card}>
          <table style={styles.table}>
            <thead><tr><th style={styles.th}>Département</th><th style={styles.th}>Utilisation</th><th style={styles.th}>Facturable</th><th style={styles.th}>Productivité</th><th style={styles.th}>Qualité</th><th style={styles.th}>On-Time</th></tr></thead>
            <tbody>
              {DATA.productionKPIs.map(kpi => {
                const dept = getDepartment(kpi.deptId);
                return (
                  <tr key={kpi.id}>
                    <td style={{ ...styles.td, fontWeight: 500, color: '#ffffff' }}>{dept?.name}</td>
                    <td style={styles.td}><div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}><div style={{ width: '50px' }}><ProgressBar value={kpi.utilization} color={kpi.utilization >= 80 ? '#00ff7f' : '#ff9800'} /></div><span>{kpi.utilization}%</span></div></td>
                    <td style={styles.td}><div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}><div style={{ width: '50px' }}><ProgressBar value={kpi.billableRate} color={kpi.billableRate >= 70 ? '#00ff7f' : '#ff9800'} /></div><span>{kpi.billableRate}%</span></div></td>
                    <td style={styles.td}>{kpi.productivity} SP/j</td>
                    <td style={styles.td}><Badge variant={kpi.quality >= 90 ? 'success' : 'warning'}>{kpi.quality}%</Badge></td>
                    <td style={styles.td}><Badge variant={kpi.onTime >= 90 ? 'success' : kpi.onTime >= 80 ? 'warning' : 'danger'}>{kpi.onTime}%</Badge></td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div></>
      )}
      {activeTab === 'valorisation' && (
        <div style={styles.card}>
          <table style={styles.table}>
            <thead><tr><th style={styles.th}>Collaborateur</th><th style={styles.th}>Heures Totales</th><th style={styles.th}>Facturables</th><th style={styles.th}>Taux %</th><th style={styles.th}>TJM</th><th style={styles.th}>Valorisation</th></tr></thead>
            <tbody>
              {DATA.valorization.map(val => {
                const emp = getEmployee(val.empId); const rate = Math.round((val.billableHours / val.totalHours) * 100);
                return (
                  <tr key={val.empId}>
                    <td style={styles.td}><div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}><Avatar name={`${emp?.firstName} ${emp?.lastName}`} size={32} /><div><div style={{ color: '#ffffff', fontWeight: 500 }}>{emp?.firstName} {emp?.lastName}</div><div style={{ fontSize: '11px', color: '#6b7394' }}>{emp?.jobTitle}</div></div></div></td>
                    <td style={styles.td}>{val.totalHours}h</td><td style={styles.td}>{val.billableHours}h</td>
                    <td style={styles.td}><Badge variant={rate >= 80 ? 'success' : rate >= 60 ? 'warning' : 'danger'}>{rate}%</Badge></td>
                    <td style={styles.td}>{formatCurrency(val.dailyRate)}</td>
                    <td style={{ ...styles.td, fontWeight: 600, color: '#00ff7f' }}>{formatCurrency(val.valorizedAmount)}</td>
                  </tr>
                );
              })}
            </tbody>
            <tfoot><tr><td colSpan={5} style={{ ...styles.td, fontWeight: 600, color: '#ffffff', textAlign: 'right' }}>Total:</td><td style={{ ...styles.td, fontWeight: 700, color: '#00ff7f', fontSize: '18px' }}>{formatCurrency(DATA.valorization.reduce((sum, v) => sum + v.valorizedAmount, 0))}</td></tr></tfoot>
          </table>
        </div>
      )}
      {activeTab === 'crma' && (
        <div style={styles.card}>
          <div style={styles.cardHeader}><span style={{ fontSize: '14px', fontWeight: 600, color: '#ffffff' }}>Alertes CRMA</span><Badge variant="danger">{DATA.crmaAlerts.length}</Badge></div>
          <div style={styles.cardBody}>
            {DATA.crmaAlerts.map(alert => {
              const dept = getDepartment(alert.deptId);
              return (
                <div key={alert.id} style={{ display: 'flex', alignItems: 'center', gap: '16px', padding: '16px', background: '#1a1d2e', borderRadius: '8px', marginBottom: '12px', border: '1px solid rgba(255,152,0,0.3)' }}>
                  <AlertTriangle size={24} color="#ff9800" />
                  <div style={{ flex: 1 }}><div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '4px' }}><span style={{ fontSize: '16px', fontWeight: 600, color: '#ffffff' }}>{alert.indicator}</span><Badge variant="warning">{alert.severity}</Badge></div><div style={{ fontSize: '13px', color: '#a8afc7' }}>{dept?.name}: {alert.value}% (seuil: {alert.threshold}%)</div></div>
                  <button style={{ ...styles.btn, ...styles.btnPrimary, padding: '8px 16px' }}><PlayCircle size={14} /> Traiter</button>
                </div>
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
};

// Placeholder Page
const PlaceholderPage = ({ title, epic, description }) => (
  <div>
    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
      <div><h1 style={{ fontFamily: 'Space Grotesk, sans-serif', fontSize: '28px', fontWeight: 700, background: 'linear-gradient(90deg, #ffffff, #00e5ff)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent', marginBottom: '4px' }}>{title}</h1><p style={{ fontSize: '14px', color: '#6b7394' }}>Epic {epic} • {description}</p></div>
    </div>
    <div style={{ ...styles.card, textAlign: 'center', padding: '60px' }}><Activity size={64} color="#6b7394" style={{ marginBottom: '20px' }} /><h2 style={{ color: '#ffffff', marginBottom: '8px' }}>Module en développement</h2><p style={{ color: '#6b7394' }}>Fonctionnalité prochainement disponible.</p></div>
  </div>
);

// Main App
const ExcellencePMApp = () => {
  const [activePage, setActivePage] = useState('dashboard');
  const [persona, setPersona] = useState('admin');
  const renderPage = () => {
    switch (activePage) {
      case 'dashboard': return <DashboardPage />;
      case 'referentiel': return <ReferentielPage />;
      case 'profils': return <ProfilsPage />;
      case 'entretiens': return <EntretiensPage />;
      case 'keypersons': return <KeyPersonsPage />;
      case 'production': return <ProductionPage />;
      case 'objectifs': return <PlaceholderPage title="Objectifs SMART" epic={13} description="Cascade d'objectifs" />;
      case 'pdi': return <PlaceholderPage title="Plans de Développement" epic={5} description="PDI et actions" />;
      case 'ladders': return <PlaceholderPage title="Career Ladders" epic={12} description="Parcours de carrière" />;
      case 'mobilite': return <PlaceholderPage title="Mobilité Interne" epic={6} description="Postes et candidatures" />;
      case 'talents': return <PlaceholderPage title="Revue des Talents" epic={7} description="Matrice 9-Box" />;
      case 'timesheets': return <PlaceholderPage title="Corrélation Timesheet" epic={11} description="Import Odoo" />;
      case 'workflows': return <PlaceholderPage title="Workflows" epic={15} description="Gestion des workflows" />;
      case 'analytics': return <PlaceholderPage title="Analytics" epic={8} description="Reporting" />;
      default: return <DashboardPage />;
    }
  };
  return (
    <div style={{ fontFamily: 'Inter, sans-serif', background: theme.colors.bgPrimary, color: theme.colors.textPrimary, minHeight: '100vh' }}>
      <style>{`@import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&family=Space+Grotesk:wght@400;500;600;700&display=swap');*{margin:0;padding:0;box-sizing:border-box;}::-webkit-scrollbar{width:6px;height:6px;}::-webkit-scrollbar-track{background:#12141f;}::-webkit-scrollbar-thumb{background:#363c58;border-radius:3px;}`}</style>
      <Sidebar activePage={activePage} setActivePage={setActivePage} />
      <div style={styles.mainWrapper}><Topbar activePage={activePage} persona={persona} setPersona={setPersona} /><div style={styles.mainContent}>{renderPage()}</div></div>
    </div>
  );
};

export default ExcellencePMApp;
