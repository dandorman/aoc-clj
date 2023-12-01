(ns aoc.y2023.d01-test
  (:require [aoc.util :as u]
            [aoc.y2023.d01 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def input (u/input 2023 1))

(deftest part-1-test
  (let [example-input (u/input 2023 1 "example1")]
    (are [input output] (= output (part-1 input))
                        example-input 142
                        input 54450)))

(deftest part-2-test
  (let [example-input (u/input 2023 1 "example2")]
    (are [input output] (= output (part-2 input))
                        example-input 281
                        input 54265)))
