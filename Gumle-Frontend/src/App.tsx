import {useEffect, useState} from 'react'
import { useRef } from 'react'
// import reactLogo from './assets/react.svg'
// import viteLogo from './assets/vite.svg'
import './App.css'
let rows=6;
let cols=5;
export type LetterState = "CORRECT" | "PRESENT" | "ABSENT"
export type StatusEnum = "LOST" | "WON" | "IN_PROGRESS"
export interface Guess{
    word: string;
    evaluation: LetterState[]
}
export interface GameResponse{
    status: StatusEnum
    guesses: Guess[],
    solution: string,
}
function createNewUuid(){
    return "admin"
}
function App() {
  const [guesses, setGuesses] = useState<Guess[]>([])

    const[currentGuess, setCurrentGuess]=useState("")
    const inputRef = useRef<HTMLInputElement>(null);
    const [uuid, setUuid]=useState<string>(()=>{return localStorage.getItem('uuid') || createNewUuid()})
    const pgName="http://localhost:8080";
    // useEffect(()=> {
    //     const test:Guess[]=[
    //         {
    //             word: "MANAT",
    //             evaluation: ["CORRECT", "PRESENT", "ABSENT", "CORRECT", "ABSENT"]
    //         }
    //     ]
    //     setGuesses(test)
    // },[])
    useEffect(() => {
        localStorage.setItem('uuid', uuid);
    }, [uuid]);
    useEffect(() => {
        const handleLoadGame = async() =>{
            try {
                const response = await fetch((pgName + `/api/game?uuid=${uuid}`), {
                    method: "GET",
                })
                if(response.ok){
                    const data = await response.json() as GameResponse;
                    setGuesses(data.guesses)
                }
            }
            catch (e){
                console.error(e)
            }
        };
        handleLoadGame();
    }, [uuid]);

    const handleSubmit=()=>{
        if(inputRef.current){
            const value = inputRef.current.value.trim()
            handleGuess(value)
            inputRef.current.value = "";
        }
    }
    const handleGuess = async(guessWord: string) =>{
        try{
            const response = await fetch((pgName + `/api/game/guess`),{
                method: "POST",
                headers: {
                    'Content-Type': "application/json"
                },
                body: JSON.stringify({
                    uuid: uuid,
                    guess: guessWord
                })
            })
            if(response.ok){
                const data = await response.json() as GameResponse;
                console.log(data)
                setGuesses(data.guesses)

            }
        }catch(e){
            console.error(e);
        }
    }


    return (
    <div id={"doc"}>
        <div id={"title"}>
            <h1>Gumle!</h1>
            <h2>a word guessing game</h2>
        </div>
        <div id={"desc"}>
            <p>This site is dedicated to the Wrocław ZOO's beloved manatee - Gumle. He is a caribbean manatee living in the ZOO's africarium section, with his twin brother Armstrong, and Abel - the only female manatee in our ZOO. Both Gumle and Armstrong are 17 years old and came from the Odense ZOO in Denmark
            The manatee's diet consists mostly of butterhead lettuce, corn shoots, mixed salads, cauliflowers, broccoli, bell peppers, cucumbers and zucchini, and the manatees tend to eat a lot - on a daily basis the manatees are fed around 100kg of food!
            </p>
        </div>
        <div>
            <div id={"game-div"}>
                <table id={"game-table"} border={1} cellPadding={5}>
                    <thead>
                    <tr><th colSpan={cols}>Guess today's word!</th></tr>
                    </thead>
                    <tbody>
                        {Array.from({length: rows}).map((_, rowIndex)=>
                            {
                                const word=guesses[rowIndex]?.word || '';
                                return(
                                    <tr key={rowIndex} id={`${rowIndex}`}>
                                        {Array.from({length: cols}).map((_, colIndex)=>{
                                            let classType = guesses[rowIndex]?.evaluation[colIndex]
                                            return(
                                                <td key={colIndex} id={`${rowIndex}_${colIndex}`} className={classType}>{word[colIndex]||''}</td>
                                            )}
                                        )}
                                    </tr>
                                )
                            }
                        )
                        }
                    </tbody>
                </table>
                <div id={"input-div"}>
                    <p>Enter your guess:</p>
                    <input type={"text"} id={"current-guess"} ref={inputRef} maxLength={5} />
                    <br/>
                    <button type={"submit"} onClick={handleSubmit}>Submit</button>
                </div>
            </div>
        </div>
    </div>
  )

}

export default App
