(ns aoc.y2024.d16-test
  (:require [aoc.util :as u]
            [aoc.y2024.d16 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input-1 (u/input 2024 16 "example1"))
(def example-input-2 (u/input 2024 16 "example2"))

(def input (u/input 2024 16))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input-1 7036
                      example-input-2 11048
                      input 74392))

#_(deftest part-2-test
    (are [input output] (= output (part-2 input))
                        example-input 0
                        #_#_input 0))
