import dayjs from 'dayjs';
import localizedFormat from 'dayjs/plugin/localizedFormat';

import 'dayjs/locale/en';
import 'dayjs/locale/uk';
import 'dayjs/locale/cs';

dayjs.extend(localizedFormat);

export default dayjs;
