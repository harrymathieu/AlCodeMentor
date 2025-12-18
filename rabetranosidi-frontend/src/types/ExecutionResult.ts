export interface ExecutionResult {
    compiled : boolean;
    compilationOutput : string;
    testsPassed : boolean;
    testFailures : string[];
}