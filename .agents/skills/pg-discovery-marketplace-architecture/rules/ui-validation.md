# UI Validation Rules

### Core Rules:
1. **Reuse Existing Input Fields**: For input fields, always use the project's common/reusable input field component if one already exists.
2. **No Per-Screen Custom Inputs**: Do **not** create a custom input field for every screen.
3. **Error State on the Input**: Input validation errors must be displayed through the input field's error message/error state.
4. **Visible Validation Messages**: Validation messages should be visible to the user when the entered value is invalid.
5. **Follow Existing Validation Architecture**: Follow the existing project architecture for handling validation and state.
6. **Check Before Creating**: Before creating a new input component, check whether an existing reusable component can handle the requirement.
