(ns aoc.y2023.d08-test
  (:require [aoc.util :as u]
            [aoc.y2023.d08 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def input (u/input 2023 8))

(deftest part-1-test
  (let [example-input-1 (u/input 2023 8 "example1")
        example-input-2 (u/input 2023 8 "example2")]
    (are [input output] (= output (part-1 input))
                        example-input-1 2
                        example-input-2 6
                        input 18023)))

(deftest part-2-test
  (let [example-input (u/input 2023 8 "example3")]
    (are [input output] (= output (part-2 input))
                        example-input 6
                        input 14449445933179)))
