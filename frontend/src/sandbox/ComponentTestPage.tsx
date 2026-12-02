import React, { useState } from 'react';
import {
  PlusIcon,
  PencilIcon,
  TrashIcon,
  MagnifyingGlassIcon,
  HomeIcon,
  UserIcon,
  DocumentIcon,
  CogIcon,
  CheckCircleIcon
} from '@heroicons/react/24/outline';
import Icon from '../components/common/Icon/Icon.tsx';
import Button from '../components/common/Button/Button.tsx';
import DataGrid, { DataGridColumn, DataGridAction } from '../components/common/DataGrid/DataGrid.tsx';
import DataPagination from '../components/common/DataPagination/DataPagination.tsx';
import FilterControls from '../components/common/FilterControls/FilterControls.tsx';
import GlobalActionsToolbar from '../components/common/GlobalActionsToolbar/GlobalActionsToolbar.tsx';
import ConfirmationDialog from '../components/common/Dialog/ConfirmationDialog/ConfirmationDialog.tsx';
import ErrorDialog from '../components/common/Dialog/ErrorDialog/ErrorDialog.tsx';
import MenuEntry from '../components/common/MenuEntry/MenuEntry.tsx';
import Layout from '../components/common/Layout/Layout.tsx';
import { FilterField } from '../components/common/FilterControls/FilterControls.tsx';
import { ActionButton } from '../components/common/GlobalActionsToolbar/GlobalActionsToolbar.tsx';
import { ErrorMessageDto } from '../components/common/Dialog/ErrorDialog/ErrorDialog.tsx';
import styles from './ComponentTestPage.module.css';
import TextInput from "../components/common/Input/TextInput/TextInput.tsx";
import DateInput from "../components/common/Input/DateInput/DateInput.tsx";
import SelectInput from "../components/common/Input/SelectInput/SelectInput.tsx";
import Form from "../components/common/Form/Form.tsx";
import { z } from 'zod';
import DateDisplay from '../components/common/Input/DateInput/DateDisplay.tsx';
import LoadingSpinner from '../components/common/LoadingSpinner/LoadingSpinner.tsx';
import ToggleSwitch from '../components/common/ToggleSwitch/ToggleSwitch.tsx';

interface SampleDataItem {
  id: number;
  name: string;
  email: string;
  role: string;
  status: string;
}

const ComponentTestPage: React.FC = () => {
  // Sample data for DataGrid
  const [sampleData] = useState<SampleDataItem[]>([
    { id: 1, name: 'John Doe', email: 'john@example.com', role: 'Admin', status: 'Active' },
    { id: 2, name: 'Jane Smith', email: 'jane@example.com', role: 'User', status: 'Active' },
    { id: 3, name: 'Bob Johnson', email: 'bob@example.com', role: 'User', status: 'Inactive' },
    { id: 4, name: 'Alice Brown', email: 'alice@example.com', role: 'Manager', status: 'Active' },
    { id: 5, name: 'Charlie Davis', email: 'charlie@example.com', role: 'User', status: 'Active' },
  ]);


  // State management
  const [currentPage, setCurrentPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [filterValues, setFilterValues] = useState<Record<string, string>>({
    name: '',
    email: '',
    role: ''
  });
  const [selectedSection, setSelectedSection] = useState<string>('');

  // Dialog states
  const [confirmDialogOpen, setConfirmDialogOpen] = useState(false);
  const [confirmVariant, setConfirmVariant] = useState<'warning' | 'danger' | 'info'>('warning');
  const [confirmSize, setConfirmSize] = useState<'sm' | 'md' | 'lg'>('md');
  const [errorDialogOpen, setErrorDialogOpen] = useState(false);

  // TextInput states
  const [textInputValue, setTextInputValue] = useState<string>('');
  // LoadingSpinner states
  const [showOverlaySpinner, setShowOverlaySpinner] = useState(false);

  const [emailTextInputValue, setEmailTextInputValue] = useState<string>('');
  const [searchTextInputValue, setSearchTextInputValue] = useState<string>('');
  const [numberTextInputValue, setNumberTextInputValue] = useState<string>('');
  const [numberTextInputError, setNumberTextInputError] = useState<string>('');

  // DateInput states
  const [basicDate, setBasicDate] = useState<Date | null>(null);
  const [labeledDate, setLabeledDate] = useState<Date | null>(new Date());
  const [constrainedDate, setConstrainedDate] = useState<Date | null>(null);

  // Form states
  const [formValues, setFormValues] = useState<Record<string, string>>({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    role: '',
    age: '',
    birthDate: '',
    startDate: '',
    endDate: '',
  });

  // Form validation errors state
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});

  // ToggleSwitch states
  const [basicToggle, setBasicToggle] = useState<boolean>(false);
  const [labeledToggleRight, setLabeledToggleRight] = useState<boolean>(true);
  const [labeledToggleLeft, setLabeledToggleLeft] = useState<boolean>(false);
  const [smallToggle, setSmallToggle] = useState<boolean>(true);
  const [mediumToggle, setMediumToggle] = useState<boolean>(true);
  const [largeToggle, setLargeToggle] = useState<boolean>(false);
  const [disabledToggleOn, setDisabledToggleOn] = useState<boolean>(true);
  const [disabledToggleOff, setDisabledToggleOff] = useState<boolean>(false);

  // Zod validation schema
  const formValidationSchema = z.object({
    firstName: z.string().min(2, 'First name must be at least 2 characters'),
    lastName: z.string().min(2, 'Last name must be at least 2 characters'),
    email: z.string().email('Please enter a valid email address'),
    password: z.string().min(8, 'Password must be at least 8 characters'),
    role: z.string().min(1, 'Please select a role'),
    age: z.string().refine((val) => !isNaN(Number(val)) && Number(val) > 18, 'Must be 18 or older'),
  });

  // Validate form and set errors
  const handleFormValidation = () => {
    const result = formValidationSchema.safeParse(formValues);
    if (!result.success) {
      const fieldErrors: Record<string, string> = {};
      result.error.issues.forEach((issue) => {
        const fieldKey = issue.path[0] as string;
        if (fieldKey && !fieldErrors[fieldKey]) {
          fieldErrors[fieldKey] = issue.message;
        }
      });
      setFormErrors(fieldErrors);
      return false;
    }
    setFormErrors({});
    console.log('Form validated successfully:', formValues);
    return true;
  };

  // DataGrid configuration
  const columns: DataGridColumn<SampleDataItem>[] = [
    { key: 'id', label: 'ID' },
    { key: 'name', label: 'Name' },
    { key: 'email', label: 'Email' },
    { key: 'role', label: 'Role' },
    {
      key: 'status',
      label: 'Status',
      formatter: (value) => (
        <span className={`${styles.status_badge} ${styles['status_' + (value as string).toLowerCase()]}`}>
          {value as string}
        </span>
      )
    }
  ];

  const actions: DataGridAction<SampleDataItem>[] = [
    {
      key: 'edit',
      label: 'Edit',
      icon: PencilIcon,
      variant: 'edit',
      onClick: (item) => console.log('Edit:', item)
    },
    {
      key: 'delete',
      label: 'Delete',
      icon: TrashIcon,
      variant: 'delete',
      onClick: (item) => console.log('Delete:', item),
      isEnabled: (item) => item.status !== 'Inactive'
    }
  ];

  // FilterControls configuration
  const filterFields: FilterField[] = [
    {
      key: 'name',
      label: 'Name',
      type: 'text',
      placeholder: 'Enter name...'
    },
    {
      key: 'email',
      label: 'Email',
      type: 'text',
      placeholder: 'Enter email...'
    },
    {
      key: 'role',
      label: 'Role',
      type: 'select',
      placeholder: 'Select role...',
      options: [
        { value: 'Admin', label: 'Admin' },
        { value: 'User', label: 'User' },
        { value: 'Manager', label: 'Manager' }
      ]
    }
  ];

  // GlobalActionsToolbar configuration
  const primaryActions: ActionButton[] = [
    {
      key: 'add',
      label: 'Add New',
      icon: PlusIcon,
      variant: 'primary',
      onClick: () => console.log('Add clicked')
    },
    {
      key: 'search',
      label: 'Search',
      icon: MagnifyingGlassIcon,
      variant: 'secondary',
      onClick: () => console.log('Search clicked')
    }
  ];

  const secondaryActions: ActionButton[] = [
    {
      key: 'delete-selected',
      label: 'Delete Selected',
      icon: TrashIcon,
      variant: 'danger',
      onClick: () => console.log('Delete selected'),
      disabled: true
    }
  ];

  // ErrorDialog configuration
  const sampleError: ErrorMessageDto = {
    timestamp: new Date().toISOString(),
    statusCode: 500,
    message: 'java.nio.file.NoSuchFileException: ./origami/sessions/60d13339-24d9-4389-9fbd-33d15ca71e91/app/backend/src/main/java/com/freschesolutions/creditcard/service/messageremoval\n' +
      '\tat java.base/sun.nio.fs.UnixException.translateToIOException(UnixException.java:92)\n' +
      '\tat java.base/sun.nio.fs.UnixException.rethrowAsIOException(UnixException.java:106)\n' +
      '\tat java.base/sun.nio.fs.UnixException.rethrowAsIOException(UnixException.java:111)\n' +
      '\tat java.base/sun.nio.fs.UnixFileAttributeViews$Basic.readAttributes(UnixFileAttributeViews.java:55)\n' +
      '\tat java.base/sun.nio.fs.UnixFileSystemProvider.readAttributes(UnixFileSystemProvider.java:148)\n' +
      '\tat java.base/java.nio.file.Files.readAttributes(Files.java:1851)\n' +
      '\tat java.base/java.nio.file.FileTreeWalker.getAttributes(FileTreeWalker.java:220)\n' +
      '\tat java.base/java.nio.file.FileTreeWalker.visit(FileTreeWalker.java:277)\n' +
      '\tat java.base/java.nio.file.FileTreeWalker.walk(FileTreeWalker.java:323)\n' +
      '\tat java.base/java.nio.file.FileTreeIterator.<init>(FileTreeIterator.java:71)\n' +
      '\tat java.base/java.nio.file.Files.walk(Files.java:3918)\n' +
      '\tat java.base/java.nio.file.Files.walk(Files.java:3973)\n' +
      '\tat com.freschesolutions.origami.codegen.documentation.ClSupportedFeaturesReportService.getUnsupportedFeatureComments(ClSupportedFeaturesReportService.java:90)\n' +
      '\tat com.freschesolutions.origami.codegen.documentation.ClSupportedFeaturesReportService.generateReport(ClSupportedFeaturesReportService.java:78)\n' +
      '\tat com.freschesolutions.origami.task.documentation.ClSupportedFeaturesReportTasklet.execute(ClSupportedFeaturesReportTasklet.java:51)\n' +
      '\tat java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)\n' +
      '\tat java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)\n' +
      '\tat java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)\n' +
      '\tat java.base/java.lang.reflect.Method.invoke(Method.java:569)\n' +
      '\tat org.springframework.aop.support.AopUtils.invokeJoinpointUsingReflection(AopUtils.java:360)\n' +
      '\tat org.springframework.aop.framework.ReflectiveMethodInvocation.invokeJoinpoint(ReflectiveMethodInvocation.java:196)\n' +
      '\tat org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:163)\n' +
      '\tat org.springframework.aop.aspectj.MethodInvocationProceedingJoinPoint.proceed(MethodInvocationProceedingJoinPoint.java:89)\n' +
      '\tat com.freschesolutions.origami.logging.SessionLogAspect.aroundTaskletExecute(SessionLogAspect.java:75)\n' +
      '\tat jdk.internal.reflect.GeneratedMethodAccessor620.invoke(Unknown Source)\n' +
      '\tat java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)\n' +
      '\tat java.base/java.lang.reflect.Method.invoke(Method.java:569)\n' +
      '\tat org.springframework.aop.aspectj.AbstractAspectJAdvice.invokeAdviceMethodWithGivenArgs(AbstractAspectJAdvice.java:649)\n' +
      '\tat org.springframework.aop.aspectj.AbstractAspectJAdvice.invokeAdviceMethod(AbstractAspectJAdvice.java:631)\n' +
      '\tat org.springframework.aop.aspectj.AspectJAroundAdvice.invoke(AspectJAroundAdvice.java:71)\n' +
      '\tat org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:184)\n' +
      '\tat org.springframework.aop.interceptor.ExposeInvocationInterceptor.invoke(ExposeInvocationInterceptor.java:97)\n' +
      '\tat org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:184)\n' +
      '\tat org.springframework.aop.framework.CglibAopProxy$DynamicAdvisedInterceptor.intercept(CglibAopProxy.java:728)\n' +
      '\tat com.freschesolutions.origami.task.documentation.ClSupportedFeaturesReportTasklet$$SpringCGLIB$$1.execute(<generated>)\n' +
      '\tat java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)\n' +
      '\tat java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)\n' +
      '\tat java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)\n' +
      '\tat java.base/java.lang.reflect.Method.invoke(Method.java:569)\n' +
      '\tat org.springframework.aop.support.AopUtils.invokeJoinpointUsingReflection(AopUtils.java:360)\n' +
      '\tat org.springframework.aop.framework.ReflectiveMethodInvocation.invokeJoinpoint(ReflectiveMethodInvocation.java:196)\n' +
      '\tat org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:163)\n' +
      '\tat org.springframework.aop.support.DelegatingIntroductionInterceptor.doProceed(DelegatingIntroductionInterceptor.java:137)\n' +
      '\tat org.springframework.aop.support.DelegatingIntroductionInterceptor.invoke(DelegatingIntroductionInterceptor.java:124)\n' +
      '\tat org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:184)\n' +
      '\tat org.springframework.aop.framework.CglibAopProxy$DynamicAdvisedInterceptor.intercept(CglibAopProxy.java:728)\n' +
      '\tat com.freschesolutions.origami.task.documentation.ClSupportedFeaturesReportTasklet$$SpringCGLIB$$0.execute(<generated>)\n' +
      '\tat org.springframework.batch.core.step.tasklet.TaskletStep$ChunkTransactionCallback.doInTransaction(TaskletStep.java:383)\n' +
      '\tat org.springframework.batch.core.step.tasklet.TaskletStep$ChunkTransactionCallback.doInTransaction(TaskletStep.java:307)\n' +
      '\tat org.springframework.transaction.support.TransactionTemplate.execute(TransactionTemplate.java:140)\n' +
      '\tat org.springframework.batch.core.step.tasklet.TaskletStep$2.doInChunkContext(TaskletStep.java:250)\n' +
      '\tat org.springframework.batch.core.scope.context.StepContextRepeatCallback.doInIteration(StepContextRepeatCallback.java:82)\n' +
      '\tat org.springframework.batch.repeat.support.RepeatTemplate.getNextResult(RepeatTemplate.java:369)\n' +
      '\tat org.springframework.batch.repeat.support.RepeatTemplate.executeInternal(RepeatTemplate.java:206)\n' +
      '\tat org.springframework.batch.repeat.support.RepeatTemplate.iterate(RepeatTemplate.java:140)\n' +
      '\t',
    path: '/api/users/123',
    method: 'GET',
    cause: 'DatabaseConnectionException',
    causeMessage: 'Failed to connect to database server at localhost:5432'
  };

  // Handlers
  const handlePageChange = (page: number) => {
    setCurrentPage(page);
  };

  const handlePageSizeChange = (size: number) => {
    setPageSize(size);
    setCurrentPage(0);
  };

  const handleFilterChange = (key: string, value: string) => {
    setFilterValues(prev => ({ ...prev, [key]: value }));
  };

  const handleApplyFilter = (values: Record<string, string>) => {
    console.log('Apply filter:', values);
  };

  const handleClearFilter = () => {
    setFilterValues({ name: '', email: '', role: '' });
    console.log('Clear filter');
  };

  const toggleSection = (section: string) => {
    setSelectedSection(selectedSection === section ? '' : section);
  };

  const handleNumberInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const value = e.target.value;
    setNumberTextInputValue(value);

    console.log('caca')

    // Validate if the value is a number
    if (value.trim() === '') {
      setNumberTextInputError('');
    } else if (Number.isNaN(Number(value))) {
      setNumberTextInputError('Please enter a valid number');
    } else {
      setNumberTextInputError('');
    }
  };

  return (
    <Layout>
      <div className={styles.component_test_page}>
        <div className={styles.page_header}>
          <h1>Component Test Page</h1>
          <p>Interactive showcase of all reusable components</p>
        </div>

        <div className={styles.components_grid}>
          {/* LoadingSpinner Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('loadingspinner')}
            >
              <h2>LoadingSpinner Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'loadingspinner' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'loadingspinner' && (
              <div className={styles.section_content}>
                <div className={styles.demo_group}>
                  <h3>Sizes</h3>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '2rem', flexWrap: 'wrap' }}>
                    <div style={{ textAlign: 'center' }}>
                      <LoadingSpinner size="small" />
                      <p style={{ marginTop: '0.5rem', fontSize: '0.875rem' }}>Small</p>
                    </div>
                    <div style={{ textAlign: 'center' }}>
                      <LoadingSpinner size="medium" />
                      <p style={{ marginTop: '0.5rem', fontSize: '0.875rem' }}>Medium</p>
                    </div>
                    <div style={{ textAlign: 'center' }}>
                      <LoadingSpinner size="large" />
                      <p style={{ marginTop: '0.5rem', fontSize: '0.875rem' }}>Large</p>
                    </div>
                    <div style={{ textAlign: 'center' }}>
                      <LoadingSpinner size="xlarge" />
                      <p style={{ marginTop: '0.5rem', fontSize: '0.875rem' }}>Extra Large</p>
                    </div>
                  </div>
                </div>

                <div className={styles.demo_group}>
                  <h3>Variants (Colors)</h3>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '2rem', flexWrap: 'wrap' }}>
                    <div style={{ textAlign: 'center' }}>
                      <LoadingSpinner size="large" variant="primary" />
                      <p style={{ marginTop: '0.5rem', fontSize: '0.875rem' }}>Primary</p>
                    </div>
                    <div style={{ textAlign: 'center' }}>
                      <LoadingSpinner size="large" variant="secondary" />
                      <p style={{ marginTop: '0.5rem', fontSize: '0.875rem' }}>Secondary</p>
                    </div>
                    <div style={{ textAlign: 'center', backgroundColor: '#1f2937', padding: '1rem', borderRadius: '0.5rem' }}>
                      <LoadingSpinner size="large" variant="white" />
                      <p style={{ marginTop: '0.5rem', fontSize: '0.875rem', color: '#fff' }}>White</p>
                    </div>
                    <div style={{ textAlign: 'center' }}>
                      <LoadingSpinner size="large" variant="inherit" />
                      <p style={{ marginTop: '0.5rem', fontSize: '0.875rem' }}>Inherit</p>
                    </div>
                  </div>
                </div>

                <div className={styles.demo_group}>
                  <h3>With Text</h3>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '2rem', flexWrap: 'wrap' }}>
                    <div style={{ textAlign: 'center' }}>
                      <LoadingSpinner size="medium" text="Loading..." />
                    </div>
                    <div style={{ textAlign: 'center' }}>
                      <LoadingSpinner size="large" variant="secondary" text="Processing data..." />
                    </div>
                    <div style={{ textAlign: 'center' }}>
                      <LoadingSpinner size="xlarge" variant="primary" text="Please wait..." />
                    </div>
                  </div>
                </div>

                <div className={styles.demo_group}>
                  <h3>Centered</h3>
                  <div style={{ border: '1px dashed #d1d5db', padding: '2rem', borderRadius: '0.5rem', minHeight: '200px' }}>
                    <LoadingSpinner size="large" centered text="Loading content..." />
                  </div>
                </div>

                <div className={styles.demo_group}>
                  <h3>Overlay (Full Screen)</h3>
                  <div className={styles.button_group}>
                    <button
                      onClick={() => {
                        setShowOverlaySpinner(true);
                        setTimeout(() => setShowOverlaySpinner(false), 3000);
                      }}
                      className={styles.demo_button + ' ' + styles.info}
                    >
                      Show Overlay Spinner (3s)
                    </button>
                  </div>
                  <p style={{ marginTop: '0.5rem', color: '#6b7280', fontSize: '0.875rem' }}>
                    Click to see a full-screen loading overlay that will auto-close after 3 seconds
                  </p>
                </div>
              </div>
            )}
          </section>

          {/* Icon Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('icon')}
            >
              <h2>Icon Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'icon' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'icon' && (
              <div className={styles.section_content}>
                <div className={styles.demo_group}>
                  <h3>Sizes</h3>
                  <div className={styles.icon_demo_row}>
                    <div className={styles.icon_demo_item}>
                      <Icon icon={HomeIcon} size="sm" />
                      <span>Small</span>
                    </div>
                    <div className={styles.icon_demo_item}>
                      <Icon icon={HomeIcon} size="md" />
                      <span>Medium</span>
                    </div>
                    <div className={styles.icon_demo_item}>
                      <Icon icon={HomeIcon} size="lg" />
                      <span>Large</span>
                    </div>
                    <div className={styles.icon_demo_item}>
                      <Icon icon={HomeIcon} size="xl" />
                      <span>Extra Large</span>
                    </div>
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Colors</h3>
                  <div className={styles.icon_demo_row}>
                    <div className={styles.icon_demo_item}>
                      <Icon icon={CheckCircleIcon} size="lg" color="primary" />
                      <span>Primary</span>
                    </div>
                    <div className={styles.icon_demo_item}>
                      <Icon icon={CheckCircleIcon} size="lg" color="secondary" />
                      <span>Secondary</span>
                    </div>
                    <div className={styles.icon_demo_item}>
                      <Icon icon={CheckCircleIcon} size="lg" color="success" />
                      <span>Success</span>
                    </div>
                    <div className={styles.icon_demo_item}>
                      <Icon icon={CheckCircleIcon} size="lg" color="warning" />
                      <span>Warning</span>
                    </div>
                    <div className={styles.icon_demo_item}>
                      <Icon icon={CheckCircleIcon} size="lg" color="danger" />
                      <span>Danger</span>
                    </div>
                    <div className={styles.icon_demo_item}>
                      <Icon icon={CheckCircleIcon} size="lg" color="info" />
                      <span>Info</span>
                    </div>
                  </div>
                </div>
              </div>
            )}
          </section>

          {/* TextInput Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('textinput')}
            >
              <h2>TextInput Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'textinput' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'textinput' && (
              <div className={styles.section_content}>
                <div className={styles.demo_group}>
                  <h3>Basic TextInput</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <TextInput
                      placeholder="Enter text..."
                      value={textInputValue}
                      onChange={(e) => setTextInputValue(e.target.value)}
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>TextInput with Label</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <TextInput
                      id="sandbox-full-name"
                      label="Full Name"
                      placeholder="Enter your full name..."
                      value={textInputValue}
                      onChange={(e) => setTextInputValue(e.target.value)}
                    />
                    <TextInput
                      id="sandbox-email"
                      label="Email Address"
                      type="email"
                      placeholder="Enter your email..."
                      value={emailTextInputValue}
                      onChange={(e) => setEmailTextInputValue(e.target.value)}
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>TextInput with Icon</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <TextInput
                      label="Search"
                      icon={MagnifyingGlassIcon}
                      placeholder="Search..."
                      value={searchTextInputValue}
                      onChange={(e) => setSearchTextInputValue(e.target.value)}
                    />
                    <TextInput
                      label="Username"
                      icon={UserIcon}
                      placeholder="Enter username..."
                    />
                    <TextInput
                      label="Home Directory"
                      icon={HomeIcon}
                      placeholder="/home/user"
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Error State</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <TextInput
                      label="Email"
                      icon={UserIcon}
                      placeholder="Enter email..."
                      error="Please enter a valid email address"
                    />
                    <TextInput
                      label="Password"
                      type="password"
                      placeholder="Enter password..."
                      error="Password must be at least 8 characters"
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Disabled State</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <TextInput
                      label="Disabled TextInput"
                      placeholder="This input is disabled"
                      disabled
                    />
                    <TextInput
                      label="Disabled with Icon"
                      icon={CogIcon}
                      placeholder="Settings"
                      value="Read only"
                      disabled
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>All TextInput Types</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <TextInput
                      label="Text"
                      type="text"
                      placeholder="Text input"
                    />
                    <TextInput
                      label="Email"
                      type="email"
                      placeholder="email@example.com"
                    />
                    <TextInput
                      label="Password"
                      type="password"
                      placeholder="Enter password"
                    />
                    <TextInput
                      label="Number"
                      type="number"
                      placeholder="123"
                      value={numberTextInputValue}
                      onChange={handleNumberInputChange}
                      error={numberTextInputError}
                    />
                    <TextInput
                      label="Date"
                      type="date"
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>TextInput with button</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <TextInput
                      label="Text"
                      type="text"
                      placeholder="Text input"
                      button={primaryActions[1]}
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Required Fields (with red asterisk *)</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <TextInput
                      label="Full Name"
                      type="text"
                      placeholder="Enter your full name..."
                      required={true}
                    />
                    <TextInput
                      label="Email Address"
                      type="email"
                      placeholder="Enter your email..."
                      required={true}
                      icon={UserIcon}
                    />
                    <TextInput
                      label="Optional Field"
                      type="text"
                      placeholder="This field is not required"
                      required={false}
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>ReadOnly Mode (renders as text)</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <TextInput
                      label="Customer Name"
                      type="text"
                      value="John Doe"
                      readOnly={true}
                    />
                    <TextInput
                      label="Email"
                      type="email"
                      value="john.doe@example.com"
                      readOnly={true}
                      icon={UserIcon}
                    />
                    <TextInput
                      label="Empty ReadOnly Field"
                      type="text"
                      value=""
                      readOnly={true}
                    />
                    <TextInput
                      label="Compare: Disabled (grayed out)"
                      type="text"
                      value="This is disabled"
                      disabled={true}
                    />
                  </div>
                </div>
              </div>
            )}
          </section>

          {/* DateInput Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('dateinput')}
            >
              <h2>DateInput Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'dateinput' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'dateinput' && (
              <div className={styles.section_content}>
                <div className={styles.demo_group}>
                  <h3>Basic DateInput</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <DateInput
                      value={basicDate}
                      onChange={(date) => setBasicDate(date)}
                      dateFormat='yy-MM.dd'
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>DateInput with Label</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <DateInput
                      id="sandbox-birth-date"
                      label="Birth Date"
                      value={labeledDate}
                      onChange={(date) => setLabeledDate(date)}
                    />
                    <DateInput
                      label="With Description"
                      description="Select your preferred date"
                      value={labeledDate}
                      onChange={(date) => setLabeledDate(date)}
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>DateInput with Min/Max Constraints</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <DateInput
                      label="Date (Next 30 days only)"
                      value={constrainedDate}
                      onChange={(date) => setConstrainedDate(date)}
                      minDate={new Date()}
                      maxDate={new Date(Date.now() + 30 * 24 * 60 * 60 * 1000)}
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>DateInput with Custom Format</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <DateInput
                      label="Date (dd/MM/yyyy)"
                      value={labeledDate}
                      onChange={(date) => setLabeledDate(date)}
                      dateFormat="dd/MM/yyyy"
                    />
                    <DateInput
                      label="Date (yyyy-MM-dd)"
                      value={labeledDate}
                      onChange={(date) => setLabeledDate(date)}
                      dateFormat="yyyy-MM-dd"
                      disabled={true}
                    />
                  </div>
                </div>
                <div className={styles.demo_info}>
                  <p><strong>Selected Dates:</strong></p>
                  <p>Basic: {basicDate?.toLocaleDateString() || 'None'}</p>
                  <p>Labeled: {labeledDate?.toLocaleDateString() || 'None'}</p>
                  <p>Constrained: {constrainedDate?.toLocaleDateString() || 'None'}</p>
                </div>
              </div>
            )}
          </section>

          {/* SelectInput Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('selectinput')}
            >
              <h2>SelectInput Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'selectinput' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'selectinput' && (
              <div className={styles.section_content}>
                <div className={styles.demo_group}>
                  <h3>SelectInput with Label</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <SelectInput
                      id="sandbox-role-select"
                      label="Role"
                      value=""
                      onChange={() => {}}
                    >
                      <option value="">Select a role...</option>
                      <option value="admin">Admin</option>
                      <option value="user">User</option>
                      <option value="manager">Manager</option>
                    </SelectInput>
                    <SelectInput
                      label="Department"
                      value=""
                      onChange={() => {}}
                    >
                      <option value="">Select a department...</option>
                      <option value="engineering">Engineering</option>
                      <option value="marketing">Marketing</option>
                      <option value="sales">Sales</option>
                    </SelectInput>
                  </div>
                </div>
              </div>
            )}
          </section>

          {/* Button Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('button')}
            >
              <h2>Button Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'button' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'button' && (
              <div className={styles.section_content}>
                <div className={styles.demo_group}>
                  <h3>Variants with Actions</h3>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '1rem', marginBottom: '1.5rem' }}>
                    <Button text="Regular Full" variant="full" action="regular" onClick={() => console.log('Clicked')} />
                    <Button text="Delete Full" variant="full" action="delete" onClick={() => console.log('Clicked')} />
                    <Button text="Success Full" variant="full" action="success" onClick={() => console.log('Clicked')} />
                    <Button text="Warning Full" variant="full" action="warning" onClick={() => console.log('Clicked')} />
                    <Button text="Info Full" variant="full" action="info" onClick={() => console.log('Clicked')} />
                  </div>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '1rem', marginBottom: '1.5rem' }}>
                    <Button text="Regular Outlined" variant="outlined" action="regular" onClick={() => console.log('Clicked')} />
                    <Button text="Delete Outlined" variant="outlined" action="delete" onClick={() => console.log('Clicked')} />
                    <Button text="Success Outlined" variant="outlined" action="success" onClick={() => console.log('Clicked')} />
                    <Button text="Warning Outlined" variant="outlined" action="warning" onClick={() => console.log('Clicked')} />
                    <Button text="Info Outlined" variant="outlined" action="info" onClick={() => console.log('Clicked')} />
                  </div>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '1rem' }}>
                    <Button text="Regular Text" variant="text" action="regular" onClick={() => console.log('Clicked')} />
                    <Button text="Delete Text" variant="text" action="delete" onClick={() => console.log('Clicked')} />
                    <Button text="Success Text" variant="text" action="success" onClick={() => console.log('Clicked')} />
                    <Button text="Warning Text" variant="text" action="warning" onClick={() => console.log('Clicked')} />
                    <Button text="Info Text" variant="text" action="info" onClick={() => console.log('Clicked')} />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Buttons with Icons</h3>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '1rem', marginBottom: '1.5rem' }}>
                    <Button text="Add New" icon={PlusIcon} iconPosition="left" variant="full" action="regular" onClick={() => console.log('Clicked')} />
                    <Button text="Search" icon={MagnifyingGlassIcon} iconPosition="left" variant="full" action="info" onClick={() => console.log('Clicked')} />
                    <Button text="Delete" icon={TrashIcon} iconPosition="left" variant="full" action="delete" onClick={() => console.log('Clicked')} />
                    <Button text="Edit" icon={PencilIcon} iconPosition="left" variant="outlined" action="regular" onClick={() => console.log('Clicked')} />
                  </div>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '1rem' }}>
                    <Button text="Next" icon={PlusIcon} iconPosition="right" variant="full" action="regular" onClick={() => console.log('Clicked')} />
                    <Button text="Continue" icon={CheckCircleIcon} iconPosition="right" variant="full" action="success" onClick={() => console.log('Clicked')} />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Icon-Only Buttons</h3>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '1rem' }}>
                    <Button icon={PlusIcon} variant="full" action="regular" onClick={() => console.log('Clicked')} />
                    <Button icon={PencilIcon} variant="full" action="info" onClick={() => console.log('Clicked')} />
                    <Button icon={TrashIcon} variant="full" action="delete" onClick={() => console.log('Clicked')} />
                    <Button icon={MagnifyingGlassIcon} variant="outlined" action="regular" onClick={() => console.log('Clicked')} />
                    <Button icon={HomeIcon} variant="outlined" action="success" onClick={() => console.log('Clicked')} />
                    <Button icon={CogIcon} variant="text" action="regular" onClick={() => console.log('Clicked')} />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Custom Colors (Override Action Colors)</h3>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '1rem', marginBottom: '1.5rem' }}>
                    <Button
                      text="Custom Purple"
                      variant="full"
                      action="regular"
                      backgroundColor="#7c3aed"
                      textColor="#ffffff"
                      onClick={() => console.log('Clicked')}
                    />
                    <Button
                      text="Custom Orange"
                      variant="full"
                      action="delete"
                      backgroundColor="#f97316"
                      textColor="#ffffff"
                      onClick={() => console.log('Clicked')}
                    />
                    <Button
                      text="Custom Pink Outlined"
                      variant="outlined"
                      action="regular"
                      textColor="#ec4899"
                      onClick={() => console.log('Clicked')}
                    />
                    <Button
                      text="Custom Teal Text"
                      variant="text"
                      action="info"
                      textColor="#14b8a6"
                      onClick={() => console.log('Clicked')}
                    />
                  </div>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '1rem' }}>
                    <Button
                      icon={CheckCircleIcon}
                      variant="full"
                      action="success"
                      backgroundColor="#8b5cf6"
                      textColor="#ffffff"
                      onClick={() => console.log('Clicked')}
                    />
                    <Button
                      icon={TrashIcon}
                      text="Custom Delete"
                      iconPosition="left"
                      variant="full"
                      action="delete"
                      backgroundColor="#fb923c"
                      textColor="#ffffff"
                      onClick={() => console.log('Clicked')}
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Disabled State</h3>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '1rem' }}>
                    <Button text="Disabled Full" variant="full" action="regular" disabled onClick={() => console.log('Should not fire')} />
                    <Button text="Disabled Outlined" variant="outlined" action="delete" disabled onClick={() => console.log('Should not fire')} />
                    <Button text="Disabled Text" variant="text" action="success" disabled onClick={() => console.log('Should not fire')} />
                    <Button icon={PlusIcon} text="Disabled with Icon" iconPosition="left" variant="full" action="info" disabled onClick={() => console.log('Should not fire')} />
                  </div>
                </div>
              </div>
            )}
          </section>

          {/* ToggleSwitch Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('toggleswitch')}
            >
              <h2>ToggleSwitch Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'toggleswitch' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'toggleswitch' && (
              <div className={styles.section_content}>
                <div className={styles.demo_group}>
                  <h3>Basic Toggle</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <ToggleSwitch
                      checked={basicToggle}
                      onChange={setBasicToggle}
                      aria-label="Basic toggle"
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Toggle with Labels</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <ToggleSwitch
                      checked={labeledToggleRight}
                      onChange={setLabeledToggleRight}
                      label="Enable notifications"
                      labelPosition="right"
                    />
                    <ToggleSwitch
                      checked={labeledToggleLeft}
                      onChange={setLabeledToggleLeft}
                      label="Dark mode"
                      labelPosition="left"
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Size Variants</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <ToggleSwitch
                      checked={smallToggle}
                      onChange={setSmallToggle}
                      label="Small toggle"
                      size="small"
                    />
                    <ToggleSwitch
                      checked={mediumToggle}
                      onChange={setMediumToggle}
                      label="Medium toggle (default)"
                      size="medium"
                    />
                    <ToggleSwitch
                      checked={largeToggle}
                      onChange={setLargeToggle}
                      label="Large toggle"
                      size="large"
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Disabled State</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <ToggleSwitch
                      checked={disabledToggleOn}
                      onChange={setDisabledToggleOn}
                      label="Disabled (ON)"
                      disabled
                    />
                    <ToggleSwitch
                      checked={disabledToggleOff}
                      onChange={setDisabledToggleOff}
                      label="Disabled (OFF)"
                      disabled
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Required Toggle (with red asterisk *)</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <ToggleSwitch
                      checked={basicToggle}
                      onChange={setBasicToggle}
                      label="Accept terms and conditions"
                      required={true}
                    />
                    <ToggleSwitch
                      checked={labeledToggleLeft}
                      onChange={setLabeledToggleLeft}
                      label="Enable notifications"
                      required={true}
                      labelPosition="left"
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>ReadOnly Mode (displays as "Yes" or "No")</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                    <ToggleSwitch
                      checked={true}
                      onChange={() => { }}
                      label="Account Status"
                      readOnly={true}
                    />
                    <ToggleSwitch
                      checked={false}
                      onChange={() => { }}
                      label="Email Verified"
                      readOnly={true}
                    />
                    <ToggleSwitch
                      checked={true}
                      onChange={() => { }}
                      label="Required + ReadOnly"
                      required={true}
                      readOnly={true}
                    />
                    <p style={{ marginTop: '0.5rem', fontSize: '0.875rem', color: '#6b7280' }}>
                      Compare with disabled (still shows switch):
                    </p>
                    <ToggleSwitch
                      checked={true}
                      onChange={() => { }}
                      label="Disabled Toggle"
                      disabled={true}
                    />
                  </div>
                </div>
                <div className={styles.demo_info}>
                  <p><strong>Toggle States:</strong></p>
                  <p>Basic: {basicToggle ? 'ON' : 'OFF'}</p>
                  <p>Label Right: {labeledToggleRight ? 'ON' : 'OFF'}</p>
                  <p>Label Left: {labeledToggleLeft ? 'ON' : 'OFF'}</p>
                  <p>Small: {smallToggle ? 'ON' : 'OFF'}</p>
                  <p>Medium: {mediumToggle ? 'ON' : 'OFF'}</p>
                  <p>Large: {largeToggle ? 'ON' : 'OFF'}</p>
                </div>
              </div>
            )}
          </section>

          {/* MenuEntry Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('menu')}
            >
              <h2>MenuEntry Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'menu' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'menu' && (
              <div className={styles.section_content}>
                <div className={styles.menu_demo_grid}>
                  <MenuEntry
                    id="home"
                    title="Home"
                    description="Go to the home page"
                    path="/home"
                    icon={HomeIcon}
                  />
                  <MenuEntry
                    id="users"
                    title="User Management"
                    description="Manage system users"
                    path="/users"
                    icon={UserIcon}
                  />
                  <MenuEntry
                    id="documents"
                    title="Documents"
                    description="Access documents"
                    path="/documents"
                    icon={DocumentIcon}
                    disabled
                  />
                  <MenuEntry
                    id="settings"
                    title="Settings"
                    description="Configure application"
                    path="/settings"
                    icon={CogIcon}
                  />
                </div>
              </div>
            )}
          </section>

          {/* GlobalActionsToolbar Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('toolbar')}
            >
              <h2>GlobalActionsToolbar Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'toolbar' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'toolbar' && (
              <div className={styles.section_content}>
                <GlobalActionsToolbar
                  primaryActions={primaryActions}
                  secondaryActions={secondaryActions}
                />
              </div>
            )}
          </section>

          {/* FilterControls Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('filter')}
            >
              <h2>FilterControls Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'filter' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'filter' && (
              <div className={styles.section_content}>
                <FilterControls
                  fields={filterFields}
                  values={filterValues}
                  onValueChange={handleFilterChange}
                  onApplyFilter={handleApplyFilter}
                  onClearFilter={handleClearFilter}
                />
              </div>
            )}
          </section>

          {/* DataGrid Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('datagrid')}
            >
              <h2>DataGrid Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'datagrid' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'datagrid' && (
              <div className={styles.section_content}>
                <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '200px' }}>
                  <DateInput
                    value={basicDate}
                    onChange={(date) => setBasicDate(date)}
                    dateFormat='YY-MM.dd'
                  /> 
                </div>
                <DataGrid
                  data={sampleData}
                  columns={columns}
                  actions={actions}
                  keyExtractor={(item) => String(item.id)}
                />
              </div>
            )}
          </section>

          {/* DataPagination Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('pagination')}
            >
              <h2>DataPagination Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'pagination' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'pagination' && (
              <div className={styles.section_content}>
                <DataPagination
                  currentPage={currentPage}
                  totalPages={5}
                  totalElements={50}
                  pageSize={pageSize}
                  onPageChange={handlePageChange}
                  onPageSizeChange={handlePageSizeChange}
                  pageSizeOptions={[5, 10, 20, 50]}
                />
              </div>
            )}
          </section>

          {/* ConfirmationDialog Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('confirmation')}
            >
              <h2>ConfirmationDialog Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'confirmation' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'confirmation' && (
              <div className={styles.section_content}>
                <div className={styles.demo_group}>
                  <h3>Variants</h3>
                  <div className={styles.button_group}>
                    <button
                      onClick={() => { setConfirmVariant('warning'); setConfirmSize('md'); setConfirmDialogOpen(true); }}
                      className={styles.demo_button + ' ' + styles.warning}
                    >
                      Warning Dialog
                    </button>
                    <button
                      onClick={() => { setConfirmVariant('danger'); setConfirmSize('md'); setConfirmDialogOpen(true); }}
                      className={styles.demo_button + ' ' + styles.danger}
                    >
                      Danger Dialog
                    </button>
                    <button
                      onClick={() => { setConfirmVariant('info'); setConfirmSize('md'); setConfirmDialogOpen(true); }}
                      className={styles.demo_button + ' ' + styles.info}
                    >
                      Info Dialog
                    </button>
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Sizes</h3>
                  <div className={styles.button_group}>
                    <button
                      onClick={() => { setConfirmVariant('warning'); setConfirmSize('sm'); setConfirmDialogOpen(true); }}
                      className={styles.demo_button + ' ' + styles.warning}
                    >
                      Small Dialog
                    </button>
                    <button
                      onClick={() => { setConfirmVariant('warning'); setConfirmSize('md'); setConfirmDialogOpen(true); }}
                      className={styles.demo_button + ' ' + styles.warning}
                    >
                      Medium Dialog
                    </button>
                    <button
                      onClick={() => { setConfirmVariant('warning'); setConfirmSize('lg'); setConfirmDialogOpen(true); }}
                      className={styles.demo_button + ' ' + styles.warning}
                    >
                      Large Dialog
                    </button>
                  </div>
                </div>
              </div>
            )}
          </section>

          {/* ErrorDialog Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('error')}
            >
              <h2>ErrorDialog Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'error' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'error' && (
              <div className={styles.section_content}>
                <div className={styles.demo_info}>
                  <p>Displays detailed error information from backend API responses with formatted error details, request information, and status codes.</p>
                </div>
                <div className={styles.button_group}>
                  <button
                    onClick={() => setErrorDialogOpen(true)}
                    className={styles.demo_button + ' ' + styles.danger}
                  >
                    Show Error Dialog (500 Error)
                  </button>
                </div>
              </div>
            )}
          </section>

          {/* Form Component */}
          <section className={styles.component_section}>
            <div
              className={styles.section_header}
              onClick={() => toggleSection('form')}
            >
              <h2>Form Component</h2>
              <span className={styles.toggle_icon}>{selectedSection === 'form' ? '−' : '+'}</span>
            </div>
            {selectedSection === 'form' && (
              <div className={styles.section_content}>
                <div className={styles.demo_group}>
                  <h3>Responsive Form (1 col → 2 col @ 640px → 3 col @ 1024px)</h3>
                  <p style={{ marginBottom: '1rem', color: '#6b7280', fontSize: '0.875rem' }}>
                    The Form lays fields out responsively on its own — resize the window to see the column count change. There is no columns prop.
                  </p>
                  <Form
                    fields={[
                      { key: 'firstName', type: 'text', label: 'First Name', placeholder: 'Enter first name...' },
                      { key: 'lastName', type: 'text', label: 'Last Name', placeholder: 'Enter last name...' },
                      { key: 'role', type: 'select', label: 'Role', options: [{ value: 'admin', label: 'Admin' }, { value: 'user', label: 'User' }, { value: 'manager', label: 'Manager' }] },
                      { key: 'email', type: 'email', label: 'Email', placeholder: 'Enter email...' },
                      { key: 'age', type: 'number', label: 'Age', placeholder: 'Enter age...' },
                      { key: 'birthDate', type: 'date', label: 'Birth Date (YY-MM-dd format)', dateFormat: 'YY-MM-dd' },
                    ]}
                    values={formValues}
                    onValueChange={(key, value) => setFormValues(prev => ({ ...prev, [key]: value }))}
                    onSubmit={() => console.log('Form submitted:', formValues)}
                  />
                </div>
                <div className={styles.demo_group}>
                  <h3>Field with Inline Lookup Button</h3>
                  <p style={{ marginBottom: '1rem', color: '#6b7280', fontSize: '0.875rem' }}>
                    A text field config can carry a button (e.g. an F4-style lookup), rendered inside the Form by TextInput.
                  </p>
                  <Form
                    fields={[
                      {
                        key: 'customerId',
                        type: 'text',
                        label: 'Customer ID',
                        placeholder: 'Pick a customer...',
                        button: {
                          key: 'customerLookup',
                          label: 'Select...',
                          onClick: () => console.log('Open customer lookup'),
                          actionType: 'regular',
                          buttonStyling: 'outlined',
                        },
                      },
                      { key: 'customerName', type: 'text', label: 'Customer Name', placeholder: 'Auto-filled from lookup...' },
                    ]}
                    values={formValues}
                    onValueChange={(key, value) => setFormValues(prev => ({ ...prev, [key]: value }))}
                  />
                </div>
                <div className={styles.demo_group}>
                  <h3>Form with Sections</h3>
                  <Form
                    sections={[
                      {
                        key: 'personal',
                        title: 'Personal Information',
                        description: 'Enter your personal details below',
                        fields: [
                          { key: 'firstName', type: 'text', label: 'First Name', placeholder: 'Enter first name...' },
                          { key: 'lastName', type: 'text', label: 'Last Name', placeholder: 'Enter last name...' },
                          { key: 'email', type: 'email', label: 'Email', placeholder: 'Enter email...' },
                          { key: 'birthDate', type: 'date', label: 'Birth Date' },
                        ],
                      },
                      {
                        key: 'account',
                        title: 'Account Settings',
                        description: 'Configure your account preferences',
                        fields: [
                          { key: 'password', type: 'password', label: 'Password', placeholder: 'Enter password...' },
                          { key: 'role', type: 'select', label: 'Role', options: [{ value: 'admin', label: 'Admin' }, { value: 'user', label: 'User' }, { value: 'manager', label: 'Manager' }] },
                        ],
                      },
                      {
                        key: 'readonly',
                        title: 'Read-Only Section',
                        description: 'This entire section is disabled',
                        disabled: true,
                        fields: [
                          { key: 'createdAt', type: 'text', label: 'Created At' },
                          { key: 'updatedAt', type: 'text', label: 'Updated At' },
                        ],
                      },
                    ]}
                    values={{ ...formValues, createdAt: '2024-01-01', updatedAt: '2024-01-15' }}
                    onValueChange={(key, value) => setFormValues(prev => ({ ...prev, [key]: value }))}
                    onSubmit={() => console.log('Form submitted:', formValues)}
                  />
                </div>
                <div className={styles.demo_group}>
                  <h3>Form with Zod Validation</h3>
                  <Form
                    fields={[
                      { key: 'firstName', type: 'text', label: 'First Name', placeholder: 'Min 2 characters...' },
                      { key: 'lastName', type: 'text', label: 'Last Name', placeholder: 'Min 2 characters...' },
                      { key: 'email', type: 'email', label: 'Email', placeholder: 'Valid email required...' },
                      { key: 'password', type: 'password', label: 'Password', placeholder: 'Min 8 characters...' },
                      { key: 'role', type: 'select', label: 'Role', options: [{ value: 'admin', label: 'Admin' }, { value: 'user', label: 'User' }, { value: 'manager', label: 'Manager' }] },
                      { key: 'age', type: 'number', label: 'Age', placeholder: 'Must be 18+...' },
                    ]}
                    values={formValues}
                    onValueChange={(key, value) => setFormValues(prev => ({ ...prev, [key]: value }))}
                    errors={formErrors}
                  />
                  <div style={{ marginTop: '1rem' }}>
                    <Button
                      text="Submit Form"
                      variant="full"
                      action="success"
                      icon={CheckCircleIcon}
                      iconPosition="left"
                      onClick={handleFormValidation}
                    />
                  </div>
                </div>
                <div className={styles.demo_group}>
                  <h3>Disabled Form</h3>
                  <Form
                    fields={[
                      { key: 'firstName', type: 'text', label: 'First Name' },
                      { key: 'lastName', type: 'text', label: 'Last Name' },
                    ]}
                    values={{ firstName: 'John', lastName: 'Doe' }}
                    disabled={true}
                  />
                </div>
                <div className={styles.demo_group}>
                  <h3>Form with Required Fields (red asterisks)</h3>
                  <Form
                    fields={[
                      { key: 'firstName', type: 'text', label: 'First Name', placeholder: 'Required field...', required: true },
                      { key: 'lastName', type: 'text', label: 'Last Name', placeholder: 'Required field...', required: true },
                      { key: 'email', type: 'email', label: 'Email', placeholder: 'Required field...', required: true },
                      { key: 'phone', type: 'text', label: 'Phone', placeholder: 'Optional field...', required: false },
                      { key: 'birthDate', type: 'date', label: 'Birth Date', required: true },
                      { key: 'notes', type: 'text', label: 'Notes', placeholder: 'Optional notes...', required: false },
                    ]}
                    values={formValues}
                    onValueChange={(key, value) => setFormValues(prev => ({ ...prev, [key]: value }))}
                  />
                </div>
                <div className={styles.demo_group}>
                  <h3>Form with ReadOnly Fields (text rendering)</h3>
                  <p style={{ marginBottom: '1rem', color: '#6b7280', fontSize: '0.875rem' }}>
                    ReadOnly fields display values as clean text instead of disabled inputs. Try setting hideOptional=true to see this effect.
                  </p>
                  <Form
                    fields={[
                      { key: 'firstName', type: 'text', label: 'First Name', readOnly: true },
                      { key: 'lastName', type: 'text', label: 'Last Name', readOnly: true },
                      { key: 'email', type: 'email', label: 'Email', readOnly: true },
                      { key: 'role', type: 'select', label: 'Role', options: [{ value: 'admin', label: 'Admin' }, { value: 'user', label: 'User' }], readOnly: true },
                      { key: 'birthDate', type: 'date', label: 'Birth Date', readOnly: true },
                      { key: 'emptyField', type: 'text', label: 'Empty ReadOnly', readOnly: true },
                    ]}
                    values={{ firstName: 'John', lastName: 'Doe', email: 'john@example.com', role: 'admin', birthDate: '2024-01-15', emptyField: '' }}
                  />
                </div>
                <div className={styles.demo_group}>
                  <h3>Form with Hidden Optional Fields (hideOptional=true)</h3>
                  <p style={{ marginBottom: '1rem', color: '#6b7280', fontSize: '0.875rem' }}>
                    When hideOptional=true, fields are rendered as readOnly text and empty optional disabled fields are hidden.
                  </p>
                  <Form
                    fields={[
                      { key: 'firstName', type: 'text', label: 'First Name', required: true },
                      { key: 'lastName', type: 'text', label: 'Last Name', required: true },
                      { key: 'nickname', type: 'text', label: 'Nickname (hidden - disabled, not required, empty)', disabled: true },
                      { key: 'middleName', type: 'text', label: 'Middle Name (visible - disabled, not required, has value)', disabled: true },
                      { key: 'email', type: 'email', label: 'Email (visible - required)', required: true },
                      { key: 'phone', type: 'text', label: 'Phone (hidden - disabled, not required, empty)', disabled: true },
                      { key: 'notes', type: 'text', label: 'Notes (visible - not disabled)', placeholder: 'Optional notes...' },
                    ]}
                    values={{ firstName: 'John', lastName: 'Doe', middleName: 'William', email: 'john@example.com', nickname: '', phone: '', notes: '' }}
                    hideOptional={true}
                  />
                </div>
                <div className={styles.demo_info}>
                  <p>currently selected birth date (with DateDisplay.tsx): <DateDisplay value={formValues.birthDate ? formValues.birthDate : "1970-01-01"} /></p>
                  <p><strong>Current Form Values:</strong> {JSON.stringify(formValues)}</p>
                </div>
              </div>
            )}
          </section>

          {/* Dialogs */}
          <ConfirmationDialog
            isOpen={confirmDialogOpen}
            onClose={() => setConfirmDialogOpen(false)}
            title={`${confirmVariant.charAt(0).toUpperCase() + confirmVariant.slice(1)} Confirmation`}
            message={`This is a ${confirmVariant} confirmation dialog with size ${confirmSize}. Are you sure you want to proceed?`}
            confirmText="Confirm"
            cancelText="Cancel"
            onConfirm={() => {
              console.log('Confirmed');
              setConfirmDialogOpen(false);
            }}
            variant={confirmVariant}
            size={confirmSize}
          />

          <ErrorDialog
            open={errorDialogOpen}
            onClose={() => setErrorDialogOpen(false)}
            error={sampleError}
          />

          {/* LoadingSpinner Overlay */}
          {showOverlaySpinner && (
            <LoadingSpinner
              size="xlarge"
              variant="primary"
              text="Loading..."
              overlay
            />
          )}
        </div>
      </div>
    </Layout>
  );
};

export default ComponentTestPage;
