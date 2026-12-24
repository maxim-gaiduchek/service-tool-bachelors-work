import dayjs from 'dayjs';
import customParseFormat from 'dayjs/plugin/customParseFormat';
import localizedFormat from 'dayjs/plugin/localizedFormat';

import 'dayjs/locale/en';
import 'dayjs/locale/uk';
import 'dayjs/locale/cs';

// antd extends the shared instance only as a side effect of its pickers
dayjs.extend(customParseFormat);
dayjs.extend(localizedFormat);

export default dayjs;
